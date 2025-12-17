## SMS-Hook

SMS message observer, will forward to webhook url

### Properties

- webhookUrl: Production build will forward to
- webhookDevUrl: Development build will forward to
- webhookProvider: Webhook provider, not in used yet
- smsKeywords: Base64 encoded string, keyword list separated by spaces
- smsRecipient: SMS recipient phone number, not in used yet

### How to test

Simulator can simulate SMS directly

```
$ adb emu sms send 1234567890 "[Test] HelloWorld - $(date)"
```

### How to build

Default will build release variant in /release folder

```
$ gradle publish
```

### Special Permissions

Some phone devices do not allow third-party app receive sms broadcast, for those device, we need integrate GMS SDK.

And most device default may prohibit launch from background, need modify the settings in AppManager manually.

Disable battery optimize can't help on this issue.

### Appendix

- https://github.com/pppscn/SmsForwarder/blob/main/app/build.gradle
- https://developers.google.com/identity/sms-retriever/user-consent/overview?utm_source=chatgpt.com&hl=zh-cn
