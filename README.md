## SMS-Hook

SMS message observer, will forward to webhook url

### Properties

- webhookUrl: Production build will forward to
- webhookDevUrl: Development build will forward to
- webhookProvider: Webhook provider, not in used yet
- smsKeywords: Base64 encoded string, keyword list separated by spaces
- smsRecipient: SMS recipient phone number, not in used yet

### How to build

```
$ gradle publish
```

### Appendix

- https://github.com/pppscn/SmsForwarder/blob/main/app/build.gradle
- https://developers.google.com/identity/sms-retriever/user-consent/overview?utm_source=chatgpt.com&hl=zh-cn
