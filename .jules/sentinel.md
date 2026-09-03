## 2025-02-14 - Fix plaintext password storage with jbcrypt

- Discovered plaintext password storage bug during registration and default account initialization.
- Added `jbcrypt` dependency to securely hash and verify passwords using bcrypt.
