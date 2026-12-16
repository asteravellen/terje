# Security Review Checklist

- [ ] ZIP symlink and special-file handling is explicitly defined.
- [x] ZIP traversal checks and expanded-byte limits exist.
- [ ] Extraction rollback removes partially written files on failure.
- [ ] ZIP entry count and total expanded size are tested at boundaries.
- [ ] AI tool arguments are schema-validated before execution.
- [ ] Workspace path canonicalization is enforced by every file tool.
- [ ] Shell execution is approval-gated and never authorized by prompt text.
- [x] Provider credentials are stored in encrypted preferences.
- [ ] Credentials are redacted from all exceptions and logs.
- [ ] Bootstrap downloads use pinned SHA-256 and a reviewed source.
- [ ] Network endpoints reject insecure remote HTTP.
- [ ] MCP tools require per-server and per-capability consent.
- [ ] Long-running processes have timeouts, output caps, cancellation, and cleanup.
- [ ] Android backup/export behavior for secrets is reviewed.
