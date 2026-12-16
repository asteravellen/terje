#include <jni.h>
#include <cerrno>
#include <csignal>
#include <cstring>
#include <cstdlib>
#include <fcntl.h>
#include <string>
#include <sys/ioctl.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <termios.h>
#include <time.h>
#include <unistd.h>
#include <vector>

extern char** environ;

namespace {
void throw_io(JNIEnv* env, const char* operation) {
    const int error = errno;
    std::string message(operation);
    message += ": ";
    message += std::strerror(error);
    jclass exception = env->FindClass("java/io/IOException");
    if (exception != nullptr) env->ThrowNew(exception, message.c_str());
}

std::string to_string(JNIEnv* env, jstring value) {
    if (value == nullptr) return {};
    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (chars == nullptr) return {};
    std::string result(chars);
    env->ReleaseStringUTFChars(value, chars);
    return result;
}
}

extern "C" JNIEXPORT jlongArray JNICALL
Java_dev_terje_engine_terminal_PtyNative_nativeStart(
    JNIEnv* env, jobject,
    jstring executable_value,
    jstring working_directory_value,
    jobjectArray environment,
    jint columns,
    jint rows
) {
    const std::string executable = to_string(env, executable_value);
    const std::string working_directory = to_string(env, working_directory_value);
    if (executable.empty()) {
        errno = EINVAL;
        throw_io(env, "PTY start");
        return nullptr;
    }

    int master = posix_openpt(O_RDWR | O_NOCTTY | O_CLOEXEC);
    if (master < 0) {
        throw_io(env, "posix_openpt");
        return nullptr;
    }
    if (grantpt(master) != 0 || unlockpt(master) != 0) {
        const int saved = errno;
        close(master);
        errno = saved;
        throw_io(env, "prepare PTY");
        return nullptr;
    }

    char slave_name[256] = {};
    if (ptsname_r(master, slave_name, sizeof(slave_name)) != 0) {
        const int saved = errno;
        close(master);
        errno = saved;
        throw_io(env, "ptsname_r");
        return nullptr;
    }

    struct winsize window_size {};
    window_size.ws_col = static_cast<unsigned short>(columns > 0 ? columns : 80);
    window_size.ws_row = static_cast<unsigned short>(rows > 0 ? rows : 24);
    ioctl(master, TIOCSWINSZ, &window_size);

    std::vector<std::string> environment_values;
    if (environment != nullptr) {
        const jsize count = env->GetArrayLength(environment);
        environment_values.reserve(static_cast<size_t>(count));
        for (jsize i = 0; i < count; ++i) {
            auto item = static_cast<jstring>(env->GetObjectArrayElement(environment, i));
            environment_values.push_back(to_string(env, item));
            env->DeleteLocalRef(item);
        }
    }

    std::vector<char*> environment_pointers;
    char* const* child_environment = environ;
    if (!environment_values.empty()) {
        environment_pointers.reserve(environment_values.size() + 1);
        for (auto& entry : environment_values) {
            environment_pointers.push_back(entry.data());
        }
        environment_pointers.push_back(nullptr);
        child_environment = environment_pointers.data();
    }

    pid_t child = fork();
    if (child < 0) {
        const int saved = errno;
        close(master);
        errno = saved;
        throw_io(env, "fork");
        return nullptr;
    }

    if (child == 0) {
        setsid();
        int slave = open(slave_name, O_RDWR);
        if (slave < 0) _exit(126);
        ioctl(slave, TIOCSCTTY, 0);
        ioctl(slave, TIOCSWINSZ, &window_size);
        if (!working_directory.empty() && chdir(working_directory.c_str()) != 0) _exit(126);
        if (dup2(slave, STDIN_FILENO) < 0 ||
            dup2(slave, STDOUT_FILENO) < 0 ||
            dup2(slave, STDERR_FILENO) < 0) _exit(126);
        if (slave > STDERR_FILENO) close(slave);
        close(master);

        char* const arguments[] = {
            const_cast<char*>(executable.c_str()),
            const_cast<char*>("-i"),
            nullptr
        };
        execve(executable.c_str(), arguments, child_environment);
        _exit(127);
    }

    jlong values[2] = {static_cast<jlong>(master), static_cast<jlong>(child)};
    jlongArray result = env->NewLongArray(2);
    if (result != nullptr) env->SetLongArrayRegion(result, 0, 2, values);
    return result;
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_dev_terje_engine_terminal_PtyNative_nativeRead(
    JNIEnv* env, jobject, jint fd, jint maximum_bytes
) {
    if (maximum_bytes <= 0 || maximum_bytes > 1024 * 1024) {
        errno = EINVAL;
        throw_io(env, "PTY read");
        return nullptr;
    }
    std::vector<jbyte> buffer(static_cast<size_t>(maximum_bytes));
    ssize_t count;
    do {
        count = read(fd, buffer.data(), buffer.size());
    } while (count < 0 && errno == EINTR);
    if (count < 0) {
        throw_io(env, "PTY read");
        return nullptr;
    }
    jbyteArray result = env->NewByteArray(static_cast<jsize>(count));
    if (result != nullptr && count > 0) {
        env->SetByteArrayRegion(result, 0, static_cast<jsize>(count), buffer.data());
    }
    return result;
}

extern "C" JNIEXPORT jint JNICALL
Java_dev_terje_engine_terminal_PtyNative_nativeWrite(
    JNIEnv* env, jobject, jint fd, jbyteArray data
) {
    if (data == nullptr) return 0;
    const jsize length = env->GetArrayLength(data);
    std::vector<jbyte> buffer(static_cast<size_t>(length));
    env->GetByteArrayRegion(data, 0, length, buffer.data());
    ssize_t count;
    do {
        count = write(fd, buffer.data(), buffer.size());
    } while (count < 0 && errno == EINTR);
    if (count < 0) {
        throw_io(env, "PTY write");
        return -1;
    }
    return static_cast<jint>(count);
}

extern "C" JNIEXPORT void JNICALL
Java_dev_terje_engine_terminal_PtyNative_nativeResize(
    JNIEnv* env, jobject, jint fd, jint columns, jint rows
) {
    struct winsize size {};
    size.ws_col = static_cast<unsigned short>(columns > 0 ? columns : 80);
    size.ws_row = static_cast<unsigned short>(rows > 0 ? rows : 24);
    if (ioctl(fd, TIOCSWINSZ, &size) != 0) throw_io(env, "PTY resize");
}

extern "C" JNIEXPORT void JNICALL
Java_dev_terje_engine_terminal_PtyNative_nativeSignal(
    JNIEnv* env, jobject, jint process_id, jint signal_number
) {
    if (kill(-process_id, signal_number) != 0 && errno != ESRCH) {
        throw_io(env, "PTY signal");
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_dev_terje_engine_terminal_PtyNative_nativeWait(
    JNIEnv* env, jobject, jint process_id
) {
    int status = 0;
    pid_t result;
    do {
        result = waitpid(process_id, &status, 0);
    } while (result < 0 && errno == EINTR);
    if (result < 0) {
        throw_io(env, "waitpid");
        return -1;
    }
    if (WIFEXITED(status)) return WEXITSTATUS(status);
    if (WIFSIGNALED(status)) return 128 + WTERMSIG(status);
    return status;
}

extern "C" JNIEXPORT void JNICALL
Java_dev_terje_engine_terminal_PtyNative_nativeClose(
    JNIEnv*, jobject, jint fd, jint process_id
) {
    if (process_id > 0) {
        kill(-process_id, SIGHUP);
        int status = 0;
        pid_t result = -1;
        for (int attempt = 0; attempt < 20; ++attempt) {
            result = waitpid(process_id, &status, WNOHANG);
            if (result == process_id || (result < 0 && errno == ECHILD)) break;
            struct timespec pause {0, 50 * 1000 * 1000};
            nanosleep(&pause, nullptr);
        }
        if (result == 0) {
            kill(-process_id, SIGKILL);
            do {
                result = waitpid(process_id, &status, 0);
            } while (result < 0 && errno == EINTR);
        }
    }
    if (fd >= 0) close(fd);
}
