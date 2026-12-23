# Folder Watching

The folder watcher redacts files as they appear in watched directories. Configure one or more locations
under `watch.locations`; each is independent.

```yaml
watch:
  locations:
    - path: "/data/intake"
      mode: poll
      pollIntervalMs: 5000
      stableForMs: 2000
      recursive: true
      output: "/data/redacted"
      done:   "/data/intake/.done"
      error:  "/data/intake/.error"
```

## Watch mechanism

The mechanism is chosen per location, because the right choice depends on the filesystem.

- **`poll`** (default) periodically scans the directory. It is robust and the only reliable option on
  network shares (SMB/NFS), where OS notifications do not fire for changes made by another host.
- **`notify`** uses OS notifications for low latency. It is for local filesystems only. A `notify`
  location also runs a slower reconcile scan, because notification events can be coalesced or dropped.

`pollIntervalMs` and `stableForMs` apply to `poll`. `recursive`, `output`, `done`, and `error` apply to
both.

## Processing a file

For each detected file the watcher:

1. **Waits until the file is fully written.** A file is processed only after its size is stable for
   `stableForMs`. Prefer having producers write to a temporary name and rename into the watched
   directory, so a partially written file is never picked up.
2. **Routes and redacts.** The file is [routed](routing.md) to a policy and engine and sent to Philter.
3. **Drains.** On success the redacted output is written to `output` and the source is moved to `done`.
   On failure the source is moved to `error`. A file never remains in the watched directory
   unprocessed, and is never left neither redacted nor flagged.

## Supported files

| File | Sent to Philter as | Result |
| --- | --- | --- |
| PDF, detected from the bytes | PDF | Redacted PDF |
| `.txt`, `.log`, `.csv` in UTF-8 | text | Redacted text |

Any other file, or a text file in another encoding, is refused, moved to `error`, and is not sent to Philter. CSV is
redacted as plain text, without column rules.

## Exactly-once

Files are tracked by path and content hash, so an unchanged file is redacted once even when the watcher
re-observes it (duplicate events, the reconcile scan, or a restart within the process lifetime). The
`output`, `done`, and `error` directories are excluded from scanning. A copy under another name is redacted
separately, and a file that failed is tried again when it is dropped again.

The processed ledger is in-memory and per-process. Because it is not shared, run only one watcher per
set of directories: two watchers on the same location would redact each file twice and contend on the
move to `done`. See [Scaling](deployment.md#scaling) for how to run multiple instances.
