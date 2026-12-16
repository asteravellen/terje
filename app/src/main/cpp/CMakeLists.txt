cmake_minimum_required(VERSION 3.22.1)
project(terje_pty LANGUAGES CXX)

add_library(terje_pty SHARED pty_bridge.cpp)

target_compile_features(terje_pty PRIVATE cxx_std_20)
target_compile_options(terje_pty PRIVATE -Wall -Wextra -Werror=return-type)
target_link_libraries(terje_pty PRIVATE log)
