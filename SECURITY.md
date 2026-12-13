# Security and privacy

Guardian reads system settings for its own process and shows device model and OS version locally. The latest counters, timing and state are kept in private SharedPreferences until cleared or uninstalled. Android backup is disabled. Device migration behavior may vary by vendor. No account, telemetry SDK, advertising, trackers, root, external storage or app network permission is requested. Android settings are opened only by user action. The launcher accepts no input data. The non-exported job requires BIND_JOB_SERVICE.

Review scope: source and build configuration. Residual risks include third-party build dependencies, OEM behavior, compromised devices and release key loss. CI has read-only source access for builds. Deployment permissions are isolated to the Pages workflow. There are no release secrets in CI. GitHub hosts the project and website under its own privacy policies.

Report sensitive findings through GitHub private vulnerability reporting if enabled. Otherwise open a minimal issue requesting a private channel. Do not post credentials, device identifiers, screenshots of personal notifications or unredacted logs.
