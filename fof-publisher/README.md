# FoF Publisher Scripts (mavenLocal)

This folder contains helper scripts to publish each FoF module project to your local Maven repository (`mavenLocal()`).

## Folder layout

Unzip these projects side-by-side into the same parent folder:

- `fof-engine-spec/`
- `fof-engine-runtime/`
- `fof-engine-navigation/`
- `fof-engine-analytics/`
- `fof-engine-data/`
- `fof-engine-core/`
- `fof-renderer-compose/`
- `fof-demo-app/` (optional)

Then run the publish script from the parent folder.

## Publish (macOS / Linux)

```bash
bash publish_all.sh
```

## Publish (Windows PowerShell)

```powershell
powershell -ExecutionPolicy Bypass -File .\publish_all.ps1
```

After publishing, open `fof-demo-app` and build/run.
