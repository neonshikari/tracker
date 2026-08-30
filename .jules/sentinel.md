## 2024-08-30 - Plaintext Passwords Found

**Vulnerability:** User passwords were saved and checked in plaintext in the database via `AuthRepository.kt`.
**Learning:** Legacy projects often store passwords in plaintext which creates massive security risks for user accounts.
**Prevention:** Always implement a salted hashing mechanism (e.g. SHA-256 with random salt, PBKDF2) for storing passwords. Additionally, include fallback upgrade mechanisms so existing plaintext users are not locked out and have their passwords rehashed on their next login.
