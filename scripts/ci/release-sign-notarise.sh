#!/usr/bin/env bash
#
# release-sign-notarise.sh -- DELIBERATE STUB installed by PHASE-01; its words
# made exact by PHASE-16 unit 9 (P16-5: steps with no infrastructure).
#
# Signing and notarisation have no infrastructure in this project: no signing
# identity, no certificate, no notarisation credential, and the release
# workflow holds no secret (scripts/ci/check-workflows.py refuses one).  So
# this step signs nothing, and says so by exiting 70 -- never 0 -- naming,
# for the runner it is on, exactly what it would need.  Nothing produced by
# this release workflow is signed or notarised; the release artefacts carry
# SHA-256 checksums (release-checksums.sh) and nothing else that vouches for
# them.
#
#   macOS:   an Apple Developer Program membership; a "Developer ID
#            Application" certificate (and a "Developer ID Installer" one for
#            a .pkg) in a keychain on the runner, for jpackage --mac-sign;
#            notarytool credentials (an App Store Connect API key, or an
#            Apple ID with an app-specific password and the team ID); then
#            xcrun notarytool submit --wait and xcrun stapler staple.
#   Windows: an Authenticode code-signing certificate (OV or EV, the latter
#            usually on a hardware token or a cloud HSM) and signtool sign
#            with an RFC 3161 timestamp server, over CometGUI.exe and the MSI.
#   Linux:   nothing is required of a tar.gz; a detached signature over
#            SHA256SUMS would need a project signing key whose public half is
#            published -- the owner's decision.
#
# Every one of them is a credential the owner would have to obtain and then
# hand to the workflow as a secret; both are the owner's decisions, not a
# phase's.  Exits 70 via scripts/ci/stub-lib.sh; making it exit 0 to turn a
# pipeline green is a gate weakening and a rejection at sign-off.

set -Eeuo pipefail
SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"

case "$(uname -s)" in
    Darwin) needs="a Developer ID Application certificate (and Developer ID Installer for a .pkg) for jpackage --mac-sign, and notarytool credentials (an App Store Connect API key, or an Apple ID, app-specific password and team ID) for xcrun notarytool submit --wait and xcrun stapler staple" ;;
    MINGW*|MSYS*|CYGWIN*) needs="an Authenticode code-signing certificate (OV or EV) and signtool sign with an RFC 3161 timestamp server, over CometGUI.exe and the MSI" ;;
    *) needs="nothing for the tar.gz itself; a detached signature over SHA256SUMS would need a project signing key with a published public key" ;;
esac

exec bash "${SCRIPT_DIR}/stub-lib.sh" \
    --script "release-sign-notarise.sh" \
    --phase  "PHASE-16" \
    --owns   "sign and notarise the native installers where infrastructure permits" \
    --spec   "specification.rst, Release pipeline" \
    --waits-for "signing and notarisation infrastructure, which this project does not have: no identity, no certificate, no credential, and no secret in the workflow (P16-5)" \
    --ci-needs "${needs}" \
    --completed-by "the owner obtains the credentials and decides how the workflow receives them; nothing here is signed until then"
