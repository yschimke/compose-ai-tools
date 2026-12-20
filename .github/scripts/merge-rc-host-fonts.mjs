#!/usr/bin/env node
// Adds a caller's own font families to the CMP/Wasm player distribution the design-artifacts
// workflow stages, so a Remote Compose document that names a face only the caller ships
// (`RemoteFontFamily.Named("digital7")`) renders in the parity gate instead of failing with
// `custom font family … has no DataFont`.
//
//   merge-rc-host-fonts.mjs --into <dist>/fonts --from <caller fonts dir>
//
// Driven by `design-artifacts-reusable.yml` (input `rc-fonts-dir`). The player reads
// `fonts.json` from beside itself (`?fontsBase=`, default `./fonts/`) through rc-players'
// `RcManifestTypefaceLoader`, and the export driver serves the whole distribution directory, so
// writing the caller's families into that manifest is all the lane needs: no driver option, no
// second server root.
//
// The rules, each pinned by merge-rc-host-fonts.test.mjs:
//  * The caller lists only its EXTRA families. They are merged over the vendored manifest, and the
//    caller wins a name clash (matched lowercased, as the loader keys families).
//  * Caller families go FIRST. The loader aliases the first `default`-role family it meets to the
//    document's unnamed family, so a caller that supplies its own default face gets it.
//  * The caller's files are copied under `host/` and their manifest entries rewritten to match, so
//    a caller file can never overwrite a vendored face another family still points at.
//  * A `file` that leaves the caller's directory — `..`, an absolute path, a URL, a backslash, or a
//    symlink pointing outside — is refused, and so is one that is missing. Refused means the run
//    fails: a font the caller asked for and silently did not get is the defect this exists to fix.

import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

/** The subdirectory of the distribution's `fonts/` the caller's files are copied into. */
export const HOST_SUBDIR = 'host'

export class FontsError extends Error {}

function readManifest(dir, what) {
  const file = path.join(dir, 'fonts.json')
  if (!fs.existsSync(file)) {
    throw new FontsError(`${what} has no fonts.json: ${file}`)
  }
  let parsed
  try {
    parsed = JSON.parse(fs.readFileSync(file, 'utf8'))
  } catch (e) {
    throw new FontsError(`${what} fonts.json is not valid JSON (${file}): ${e.message}`)
  }
  if (!parsed || typeof parsed !== 'object' || !Array.isArray(parsed.families)) {
    throw new FontsError(`${what} fonts.json has no "families" array: ${file}`)
  }
  return parsed
}

/** Whether [file] is a plain relative path that cannot leave the directory it is resolved in. */
export function isSafeRelativeFile(file) {
  if (typeof file !== 'string' || file === '') return false
  if (file.includes(':') || file.includes('\\') || file.includes('%')) return false
  if (path.posix.isAbsolute(file)) return false
  return file.split('/').every((segment) => segment !== '' && segment !== '.' && segment !== '..')
}

/**
 * Merge the caller manifest in [fromDir] into the distribution manifest in [intoDir], copying the
 * caller's files to `<intoDir>/host/`. Returns the names of the caller's families and of the
 * vendored ones they replaced.
 */
export function mergeHostFonts({ intoDir, fromDir }) {
  const base = readManifest(intoDir, 'The staged player distribution')
  const extra = readManifest(fromDir, 'rc-fonts-dir')
  const fromReal = fs.realpathSync(fromDir)

  const copies = new Map()
  const families = extra.families.map((family, i) => {
    if (!family || typeof family.name !== 'string' || family.name.trim() === '') {
      throw new FontsError(`rc-fonts-dir fonts.json: family #${i} has no "name"`)
    }
    if (!Array.isArray(family.fonts) || family.fonts.length === 0) {
      throw new FontsError(`rc-fonts-dir fonts.json: family "${family.name}" lists no fonts`)
    }
    const fonts = family.fonts.map((font) => {
      const file = font && font.file
      if (!isSafeRelativeFile(file)) {
        throw new FontsError(
          `rc-fonts-dir fonts.json: family "${family.name}" names ${JSON.stringify(file)}, which is not a relative path inside the directory`,
        )
      }
      const source = path.join(fromDir, file)
      if (!fs.existsSync(source)) {
        throw new FontsError(`rc-fonts-dir fonts.json: family "${family.name}" names ${file}, which does not exist`)
      }
      const real = fs.realpathSync(source)
      if (!real.startsWith(fromReal + path.sep) || !fs.statSync(real).isFile()) {
        throw new FontsError(
          `rc-fonts-dir fonts.json: family "${family.name}" names ${file}, which resolves outside the directory or is not a file`,
        )
      }
      copies.set(file, real)
      return { ...font, file: `${HOST_SUBDIR}/${file}` }
    })
    return { ...family, fonts }
  })

  const callerNames = new Set(families.map((f) => f.name.toLowerCase()))
  const replaced = []
  const kept = base.families.filter((family) => {
    const clash = family && typeof family.name === 'string' && callerNames.has(family.name.toLowerCase())
    if (clash) replaced.push(family.name)
    return !clash
  })

  const hostDir = path.join(intoDir, HOST_SUBDIR)
  fs.rmSync(hostDir, { recursive: true, force: true })
  for (const [file, real] of copies) {
    const target = path.join(hostDir, file)
    fs.mkdirSync(path.dirname(target), { recursive: true })
    fs.copyFileSync(real, target)
  }

  const merged = { ...base, families: [...families, ...kept] }
  fs.writeFileSync(path.join(intoDir, 'fonts.json'), JSON.stringify(merged, null, 2) + '\n')
  return { added: families.map((f) => f.name), replaced }
}

function parseArgs(argv) {
  const out = {}
  for (let i = 0; i < argv.length; i++) {
    const key = argv[i]
    if (key === '--into' || key === '--from') {
      out[key.slice(2)] = argv[++i]
    } else {
      throw new FontsError(`unknown argument ${key}`)
    }
  }
  if (!out.into || !out.from) throw new FontsError('usage: merge-rc-host-fonts.mjs --into <dist fonts dir> --from <caller fonts dir>')
  return out
}

if (process.argv[1] && fs.realpathSync(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    const args = parseArgs(process.argv.slice(2))
    if (!fs.existsSync(args.from) || !fs.statSync(args.from).isDirectory()) {
      throw new FontsError(`rc-fonts-dir is not a directory: ${args.from}`)
    }
    const { added, replaced } = mergeHostFonts({ intoDir: args.into, fromDir: args.from })
    console.log(`rc-fonts: added ${added.join(', ')} to ${path.join(args.into, 'fonts.json')}`)
    if (replaced.length > 0) console.log(`rc-fonts: caller replaced vendored ${replaced.join(', ')}`)
  } catch (e) {
    if (!(e instanceof FontsError)) throw e
    console.error(`::error title=rc-fonts-dir::${e.message}`)
    process.exit(1)
  }
}
