# DeskCraft – Security Policy & Development Guidelines

## 1. Security Objective

DeskCraft is an offline-first personal management application designed to store and manage sensitive personal information locally on the user's Android device.

The application may contain:

- Personal information and contacts.
- Financial records and budgets.
- Investment information.
- Personal notes and documents.
- Photos and memories.
- Travel and booking information.
- Passwords or other confidential information, if such functionality is implemented.
- Application preferences and personal activities.

Security and privacy must be treated as core application requirements.

Every developer and AI coding agent working on DeskCraft must follow the security guidelines defined in this document.

**Primary principle: User data belongs to the user. It must remain private, protected and under the user's control.**

---

## 2. Offline-First Architecture

DeskCraft must operate primarily without an internet connection.

Mandatory rules:

1. All core application functionality must work offline.
2. Personal information must be stored locally on the device.
3. Do not transmit user information to external servers.
4. Do not introduce cloud synchronization without explicit product approval.
5. Do not add unnecessary network permissions.
6. Do not introduce third-party analytics or tracking services.
7. Do not send personal information to external APIs.
8. Do not use remote services for authentication.
9. Do not download or execute remote code.
10. Do not introduce advertising SDKs or tracking libraries.

If an external integration is introduced in the future, it must be explicitly approved, documented and configurable.

The application must continue working when:
- Internet is unavailable.
- Airplane mode is enabled.
- External services are unavailable.
- Network permissions are denied.

Do not assume that an application is secure simply because it operates offline.

---

## 3. Authentication & Application Lock

DeskCraft must maintain secure application authentication.

### Authentication requirements

- Preserve the existing username/password authentication mechanism.
- Never store passwords in plain text.
- Never hardcode default credentials.
- Never log authentication credentials.
- Implement secure password verification using an established password-hashing algorithm such as Argon2id, scrypt or PBKDF2 with appropriate parameters.
- Generate unique salts for password hashing.
- Implement appropriate failed-login protections.

### Biometric authentication

Use AndroidX BiometricPrompt API.

Supported authentication:
- Fingerprint.
- Face recognition on supported devices.
- Android device credential fallback.

Rules:

1. Never store fingerprint or facial biometric data.
2. Never attempt to access raw biometric information.
3. Store only biometric authentication preferences.
4. Use Android's biometric authentication framework.
5. Check biometric availability before displaying the authentication option.
6. Handle authentication cancellation and failure securely.
7. Never bypass application authentication after biometric failure.
8. Require normal authentication when biometric enrollment or security requirements change, according to the authentication policy.

### Session management

- Lock the application after the configured inactivity period.
- Lock the application when the user explicitly requests it.
- Protect sensitive screens when the app enters the background.
- Do not expose sensitive information in the Android recent-apps screen.
- Do not retain authenticated state indefinitely.
- Clear sensitive temporary data when the session ends.

---

## 4. Local Database Security

All personal application data must be protected.

### Database requirements

- Store application data inside Android application-private storage.
- Never store the database in publicly accessible shared storage.
- Do not expose database files through external file providers without proper access controls.
- Use parameterized database queries.
- Prevent SQL injection.
- Validate all database inputs.
- Use database transactions for important financial operations.
- Protect database migrations from accidental data loss.

### Database encryption

Evaluate and implement an established encrypted database solution, such as SQLCipher for SQLite, if compatible with the existing database architecture.

Requirements:

1. Encrypt sensitive database contents at rest.
2. Generate encryption keys securely.
3. Protect database encryption keys using Android Keystore.
4. Never hardcode encryption keys.
5. Never store encryption keys beside the encrypted database.
6. Never log encryption keys.
7. Never expose encryption keys through application preferences.
8. Handle key invalidation and recovery carefully.

If database encryption is implemented, existing database records must be migrated safely without data loss.

Do not claim the database is encrypted unless encryption has actually been implemented and verified.

---

## 5. Secure File & Attachment Storage

DeskCraft may store:

- Photos.
- Documents.
- PDF files.
- Personal attachments.
- Voice recordings.
- Exported reports.

Security requirements:

- Store private files in application-private storage.
- Do not expose private attachments through public directories.
- Use Android Photo Picker and Storage Access Framework where appropriate.
- Request only the minimum permissions necessary.
- Validate imported file types and sizes.
- Generate safe internal filenames.
- Prevent path traversal attacks.
- Avoid trusting user-supplied filenames.
- Protect sensitive files with encryption where appropriate.
- Do not automatically upload attachments.
- Clean up temporary files when they are no longer required.

Never delete the user's original gallery photos when removing a DeskCraft reference.

---

## 6. Android Keystore & Cryptography

Use Android Keystore for protecting application-managed cryptographic keys.

Rules:

- Never implement custom cryptographic algorithms.
- Use established Android cryptographic APIs.
- Use AES-256-GCM for authenticated encryption where appropriate.
- Use secure random number generation.
- Use unique nonces/IVs according to the cryptographic algorithm's requirements.
- Never reuse an AES-GCM nonce with the same key.
- Separate encryption keys from encrypted data.
- Never hardcode encryption secrets.
- Never store keys in plain SharedPreferences.
- Never commit cryptographic keys to GitHub.

Use authenticated encryption to protect data integrity as well as confidentiality.

Use Android Keystore-backed key protection wherever technically appropriate.

---

## 7. Secure Preferences & Configuration

Application settings may include security-related preferences.

Use encrypted storage for sensitive preferences.

Rules:

- Do not store passwords in SharedPreferences.
- Do not store encryption keys in SharedPreferences.
- Do not store sensitive authentication tokens in plain text.
- Do not expose security settings through external intents.
- Validate imported preferences before applying them.
- Prevent unauthorized modification of security settings.

Non-sensitive preferences such as theme, font size and dashboard layout may use ordinary local preference storage.

---

## 8. Backup & Restore Security

DeskCraft must support secure local backup and restore.

### Backup requirements

- Allow users to create local backups.
- Provide optional password-protected backup files.
- Encrypt backups containing sensitive information.
- Use authenticated encryption.
- Do not include encryption keys in backup files.
- Do not automatically upload backups.
- Warn users before exporting sensitive information.
- Provide backup creation date and application version.

### Restore requirements

- Validate backup structure before restoration.
- Verify backup integrity and authentication.
- Reject corrupted or invalid backups.
- Prevent malicious file path extraction.
- Validate imported database records.
- Preserve existing data unless the user explicitly confirms replacement.
- Create a recovery backup before destructive restoration.

A backup password must never be stored inside the backup itself.

Document how users can recover their data if device-specific Keystore keys become unavailable.

---

## 9. Network & Internet Security

DeskCraft is designed to work offline.

Network access must not be introduced unless explicitly required and approved.

Before introducing any network-related dependency:

1. Explain why network access is required.
2. Identify the information being transmitted.
3. Identify the destination.
4. Obtain explicit product approval.
5. Document the functionality and privacy implications.

Do not introduce:
- Background data transmission.
- Automatic cloud uploads.
- Remote telemetry.
- Unapproved analytics.
- External tracking.
- Automatic synchronization.
- Hidden API communication.

If a future integration requires internet access, it must use secure HTTPS communication and follow a documented data-sharing policy.

---

## 10. Android Permissions

Follow the principle of least privilege.

Request only permissions required by an actively used feature.

Examples:

| Permission | Purpose |
|---|---|
| USE_BIOMETRIC | Biometric authentication |
| POST_NOTIFICATIONS | User notifications |
| READ_MEDIA_IMAGES | Only when specifically required by a feature |
| CAMERA | Only when camera functionality is implemented |
| RECORD_AUDIO | Only when voice recording is implemented |
| RECEIVE_BOOT_COMPLETED | Only when approved scheduled functionality requires it |

Prefer Android Photo Picker over broad gallery access.

Do not request:
- Accessibility permissions without an approved accessibility feature.
- Device administrator privileges.
- Unnecessary location permissions.
- Unnecessary contacts or call-log access.
- Unnecessary background execution permissions.

Review AndroidManifest.xml whenever a dependency introduces additional permissions.

---

## 11. Android Home Screen Widget Security

Widgets must not expose sensitive information unnecessarily.

Rules:

- Do not display confidential financial information by default when the application is locked.
- Provide configurable widget privacy settings.
- Allow users to hide sensitive widget content.
- Do not expose private notes on the home screen without explicit user configuration.
- Do not expose authentication information through widget actions.
- Validate all widget navigation intents.
- Do not allow widgets to bypass application authentication.

When privacy mode is enabled, display generic information or a locked-state message instead of sensitive content.

---

## 12. Logging & Debugging Security

Never log:

- Passwords.
- Password hashes.
- Encryption keys.
- Biometric information.
- Sensitive financial information.
- Personal documents.
- Private note content.
- Authentication secrets.
- Sensitive database records.

Requirements:

- Remove debug logs containing personal information.
- Avoid verbose production logging.
- Sanitize exception messages.
- Do not expose internal database paths.
- Do not include confidential information in crash reports.
- Ensure release builds do not expose debugging functionality.

Use safe, non-sensitive diagnostic messages.

---

## 13. Secure Coding Practices

Every code modification must follow secure development practices.

Mandatory rules:

1. Validate user inputs.
2. Use parameterized database queries.
3. Avoid unsafe deserialization.
4. Validate imported files.
5. Handle exceptions securely.
6. Prevent unauthorized activity access.
7. Protect exported data.
8. Avoid unnecessary permissions.
9. Do not expose internal application data.
10. Prevent insecure implicit intents.
11. Validate deep links and widget intents.
12. Avoid insecure temporary file storage.

Do not disable Android security protections to solve implementation or compatibility problems.

---

## 14. Dependency Security

Before introducing a new library:

- Verify that it is maintained.
- Check its official source.
- Review its permissions.
- Review its security implications.
- Avoid unnecessary dependencies.
- Prefer established AndroidX libraries.
- Check for known vulnerabilities.
- Avoid abandoned or untrusted libraries.

Do not introduce dependencies that silently collect or transmit user information.

Document every security-relevant dependency added to the project.

---

## 15. GitHub & Source Code Security

The repository must never contain:

- Passwords.
- Encryption keys.
- API secrets.
- Private certificates.
- Signing keystores.
- Keystore passwords.
- Personal database files.
- Real user backups.
- Sensitive test information.

Requirements:

- Maintain a proper .gitignore.
- Keep release signing credentials outside source control.
- Use local secure configuration for development.
- Review changes before committing.
- Do not include private user data in test fixtures.
- Protect GitHub releases and build artifacts appropriately.

If a secret is accidentally committed, removing it from the latest commit is not sufficient. Rotate or revoke the exposed secret.

---

## 16. Privacy & Data Ownership

DeskCraft must respect user data ownership.

- Do not collect unnecessary personal information.
- Do not sell or share personal data.
- Do not introduce hidden tracking.
- Do not transmit personal data without explicit consent.
- Provide clear data export functionality.
- Provide clear data deletion functionality.
- Explain what happens when application data is deleted.
- Keep private data under the user's control.

Data deletion must include associated local files and database records where appropriate.

---

## 17. Secure Development Workflow

Before implementing any feature, the development agent must:

1. Inspect the existing implementation.
2. Identify the data being accessed.
3. Identify required permissions.
4. Evaluate possible security risks.
5. Reuse established security utilities.
6. Avoid unnecessary architectural changes.
7. Preserve existing data.
8. Test failure and recovery scenarios.

After implementation:

1. Review modified files.
2. Inspect AndroidManifest.xml changes.
3. Inspect newly introduced dependencies.
4. Check for accidental data exposure.
5. Verify authentication behavior.
6. Verify encryption behavior where implemented.
7. Run application tests.
8. Report security limitations honestly.

Never claim that a feature is secure simply because the implementation compiles successfully.

---

## 18. Mandatory Rules for AI Coding Agents

Any AI agent working on DeskCraft must strictly follow these instructions:

- Never remove or weaken existing security protections.
- Never bypass authentication.
- Never disable encryption to resolve an implementation issue.
- Never expose private information for debugging.
- Never introduce unauthorized network communication.
- Never hardcode passwords or secrets.
- Never store sensitive information in plain text.
- Never modify security-sensitive functionality without inspecting its existing implementation.
- Never introduce additional permissions without justification.
- Never replace established security mechanisms with custom implementations.
- Never delete user data during migrations or refactoring.
- Never silently change backup or encryption behavior.

If a requested feature conflicts with this security policy, explain the conflict before implementing it.

---

## 19. Security Testing Checklist

Every release must be checked against the following requirements.

### Authentication
- [ ] Username/password authentication works.
- [ ] Biometric authentication works on supported devices.
- [ ] Device credential fallback works.
- [ ] Failed authentication does not bypass security.
- [ ] Application lock timeout works.
- [ ] Background privacy protection works.

### Data protection
- [ ] Database is stored in private application storage.
- [ ] Database encryption is verified if implemented.
- [ ] Encryption keys are protected.
- [ ] Sensitive preferences are protected.
- [ ] Private attachments are not publicly accessible.
- [ ] Temporary files are handled securely.

### Offline operation
- [ ] Core features work without internet.
- [ ] No unauthorized network communication occurs.
- [ ] No hidden telemetry exists.
- [ ] No unauthorized synchronization occurs.

### Backup
- [ ] Backup integrity is verified.
- [ ] Encrypted backups cannot be read without the password.
- [ ] Invalid backups are rejected.
- [ ] Restore does not unexpectedly overwrite data.

### Release security
- [ ] No secrets are committed.
- [ ] No sensitive logs remain.
- [ ] Debug functionality is disabled in release builds.
- [ ] Manifest permissions are reviewed.
- [ ] Dependencies are reviewed.

---

## 20. Final Security Principle

DeskCraft is a personal offline-first application.

Its most important responsibility is protecting the user's personal information.

**Security must never be sacrificed for convenience, visual appearance or development speed.**

Every feature must be designed with privacy, confidentiality, integrity, availability and user control in mind.

When security cannot be guaranteed, the limitation must be documented honestly rather than presenting the feature as fully secure.
