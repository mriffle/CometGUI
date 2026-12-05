# Sphinx configuration for the CometGUI documentation tree.
#
# Owned by Phase 01. Deliberately minimal: the project virtualenv holds Sphinx
# and its own dependencies and nothing else, and every extension or theme added
# here becomes a dependency Read the Docs must install as well. Anything added
# must also be pinned in docs/requirements.txt.
#
# The documentation gate is scripts/ci/docs-build.sh, which runs exactly
#     sphinx-build -n -W -b html docs docs/_build/html
# as required by R-DOC-05, plus a second strict build over the project
# documents that live outside this tree (README.rst, ONBOARDING.rst,
# STATUS.rst, DECISIONS.rst, specification.rst, CONTRIBUTING.rst, phases/ and
# handoffs/).

# -- Project information -----------------------------------------------------

project = "CometGUI"
author = "Michael Riffle and the University of Washington"
copyright = "2026, Michael Riffle and the University of Washington"

# The version is read from the one place it is written, the parent POM's
# <version> (pom.xml at the repository root), and never repeated here
# (PHASE-16 unit 9 round 2).  The root is walked up to, as _project_root below
# does, because docs-build.sh's self-test reads this file from a copy under
# _build/.  A build that cannot read exactly one version is refused.
def _project_version():
    import re
    from pathlib import Path

    here = Path(__file__).resolve().parent
    roots = [c for c in (here, *here.parents) if (c / "specification.rst").is_file() and (c / "pom.xml").is_file()]
    if not roots:
        raise RuntimeError(f"no project root with pom.xml at or above {here}")
    pom = roots[0] / "pom.xml"
    found = re.findall(r"^  <version>([^<]+)</version>$", pom.read_text(encoding="utf-8"), re.M)
    if len(found) != 1:
        raise RuntimeError(f"{pom} names {len(found)} project versions; expected exactly one")
    return found[0]


version = release = _project_version()

# -- General configuration ---------------------------------------------------

extensions = []

root_doc = "index"
source_suffix = {".rst": "restructuredtext"}
templates_path = []

exclude_patterns = [
    # The HTML output lands inside the source tree (docs/_build/html), because
    # R-DOC-05 fixes that exact command line.
    "_build",
    # Generated reStructuredText fragments pulled into pages with `.. include::`
    # (Phase 05 unit 11, see the extension point below). They are not documents
    # and must never be read as such; `.. include::` reads them directly, so
    # excluding them here costs nothing and stops one ever becoming an orphan
    # page if it is given a .rst suffix by mistake.
    "_generated",
    "requirements.txt",
    "Thumbs.db",
    ".DS_Store",
]

# Nitpicky mode is passed on the command line as -n by the documentation gate.
# It is also set here because Read the Docs has no configuration key for it:
# .readthedocs.yaml can supply -W (fail_on_warning) but not -n, and R-DOC-05
# requires both. Setting it here makes the hosted build as strict as the local
# gate rather than less strict.
nitpicky = True

# No suppress_warnings and no nitpick_ignore. Warnings are errors under -W and
# a warning that cannot be fixed honestly is a finding to report, never
# something to silence here.

# -- HTML output -------------------------------------------------------------

# Stock Sphinx theme: shipped with Sphinx itself, so it adds no dependency.
html_theme = "alabaster"
html_static_path = []
html_title = "CometGUI documentation"


# -- Link check (scripts/ci/nightly-linkcheck.sh) ------------------------------
#
# The developer pages cite Comet's source by line, as
# https://github.com/UWPR/Comet/blob/<tag>/<file>#L<n>-L<m>.  GitHub draws those
# line anchors in the browser with JavaScript; they are never in the HTML the
# builder fetches, so checking them reports "Anchor not found" for every one,
# right or wrong, and fetching a large source page once per anchor drew 504s and
# 429s from GitHub (Phase 06 exit gate, 2026-10-02: 57 "broken", none of them a
# missing file).  So for GitHub source views the anchor is not checked and the
# URL still is: a renamed file or a mistyped tag stays red.  What this does not
# prove is that a cited line range is the right one; the citations name a fixed
# release tag, so the lines cannot drift under them.
linkcheck_anchors_ignore_for_url = [r"https://github\.com/[^/]+/[^/]+/blob/.*"]
# Gentler on one host: fewer parallel requests, and wait out a 429 rather than
# reporting it broken.  Sphinx's wait after a 429 with no Retry-After (GitHub's
# web pages send none) starts at 60 s and doubles per 429; the limit below caps
# one wait, and the next 429 after a capped wait reports the link broken.
linkcheck_workers = 4
linkcheck_rate_limit_timeout = 600.0
# Sphinx asks once per distinct link, anchor included, so the anchors above each
# sent the same request to the same GitHub page (one page 38 times, 2026-12-05)
# and drew the 429s.  scripts/linkcheck_once.py, set up in setup() below for the
# linkcheck builder only, sends each distinct request once and reports its
# answer for every link that shares it; every link keeps its own row.


# -- Extension points --------------------------------------------------------
#
# R-DOC-03: the traceability report is generated here, during the documentation
# build, so that an incomplete map is a documentation build failure rather than
# something noticed later. The generator lives in scripts/traceability (standard
# library only, so it adds nothing to docs/requirements.txt) and is also
# runnable on its own as `bash scripts/ci/traceability.sh`.
#
# The gap this closes: developer/traceability.rst is gitignored and generated,
# so a fresh clone has no such file and the developer toctree would fail with
#     toctree contains reference to nonexisting document 'developer/traceability'
# The builder-inited handler below writes the page before Sphinx reads the
# source tree, which is why a fresh extraction of HEAD now builds.

import sys
from pathlib import Path

from sphinx.errors import ExtensionError
from sphinx.util import logging as sphinx_logging

_LOGGER = sphinx_logging.getLogger(__name__)
_CONF_DIR = Path(__file__).resolve().parent


def _project_root(start):
    """The directory holding specification.rst and phases/, at or above ``start``.

    Walked rather than assumed to be ``_CONF_DIR.parent``: this configuration is
    also read from copies of the documentation tree -- scripts/ci/docs-build.sh
    makes one under _build/ for its self-test -- and the generator's inputs live
    in the real repository either way.
    """
    for candidate in (start, *start.parents):
        if (candidate / "specification.rst").is_file() and (candidate / "phases").is_dir():
            return candidate
    return None


def _generate_traceability_report(app):
    """builder-inited handler: write developer/traceability.rst or fail the build."""
    root = _project_root(_CONF_DIR)
    if root is None:
        raise ExtensionError(
            f"traceability: no project root at or above {_CONF_DIR} (looked for a "
            "directory holding both specification.rst and phases/). The "
            "traceability report required by R-DOC-03 cannot be generated."
        )
    scripts_dir = str(root / "scripts")
    if scripts_dir not in sys.path:
        sys.path.insert(0, scripts_dir)
    try:
        import traceability
    except ImportError as error:  # pragma: no cover - environment failure
        raise ExtensionError(
            f"traceability: cannot import the report generator from {scripts_dir}: "
            f"{error}"
        ) from None

    target = Path(app.srcdir) / traceability.REPORT_RELATIVE_PATH
    try:
        written, project = traceability.generate(root, target)
    except traceability.TraceabilityError as error:
        raise ExtensionError(
            "traceability: the traceability report is not complete, so the "
            "documentation build fails (R-DOC-03).\n\n"
            f"{error}\n\n"
            "Fix docs/traceability-map.toml, or the phase document it disagrees "
            "with, and run `bash scripts/ci/traceability.sh`."
        ) from None

    # Exit code 0 proves nothing, and neither does "no exception": check the page.
    if not written.is_file() or written.stat().st_size == 0:
        raise ExtensionError(
            f"traceability: the generator reported success but {written} is missing "
            "or empty."
        )
    tally = traceability.counts(project)
    _LOGGER.info(
        "[traceability] wrote %s: %d R- rules, %d AC- criteria "
        "(%d automated, %d partial, %d planned, %d human sign-off, %d unmet)",
        written.relative_to(Path(app.srcdir)),
        tally["rules"],
        tally["criteria"],
        tally["automated"],
        tally["partial"],
        tally["planned"],
        tally["human sign-off"],
        tally["unmet"],
    )


#
# Phase 05 unit 11: the tool-artefact fragments, generated the same way and for
# the same reason. platform_support.rst's artefact matrix and
# developer/tool_registry.rst's provenance table are restatements of
# manifests/tools.json -- the platforms each build is published for, the size of
# each transfer, the capability each row declares and on what evidence, and
# every URL, digest and licence the installer pins. Typed into a page, that is a
# second copy of the manifest with nothing keeping it in step. Generated here,
# there is no stored copy to diverge, and a manifest the generator refuses fails
# the documentation build instead of producing a page that is quietly wrong.
#
# The pages pull the fragments in with `.. include::`, which is read after this
# handler has run, so a fresh clone (where docs/_generated/ does not exist)
# builds. A missing fragment is an error under -W, not a silently empty page.


def _generate_tool_matrix(app):
    """builder-inited handler: write docs/_generated/*.rsti or fail the build."""
    root = _project_root(_CONF_DIR)
    if root is None:
        raise ExtensionError(
            f"toolmatrix: no project root at or above {_CONF_DIR} (looked for a directory "
            "holding both specification.rst and phases/). The tool artefact manifest "
            "cannot be found, so the platform matrix and the artefact provenance table "
            "cannot be generated."
        )
    scripts_dir = str(root / "scripts")
    if scripts_dir not in sys.path:
        sys.path.insert(0, scripts_dir)
    try:
        import toolmatrix
    except ImportError as error:  # pragma: no cover - environment failure
        raise ExtensionError(
            f"toolmatrix: cannot import the generator from {scripts_dir}: {error}"
        ) from None

    out_dir = Path(app.srcdir) / toolmatrix.OUTPUT_RELATIVE_DIR
    try:
        summary = toolmatrix.generate(root, out_dir)
    except toolmatrix.ToolMatrixError as error:
        raise ExtensionError(
            "toolmatrix: the tool artefact manifest was rejected, so the documentation "
            "build fails rather than publishing a platform matrix built from it.\n\n"
            f"{error}\n\n"
            "Fix manifests/tools.json, or scripts/toolmatrix.py, and run "
            "`python3 scripts/toolmatrix.py --check`."
        ) from None

    _LOGGER.info(
        "[toolmatrix] wrote %s: %d artefact record(s), %d companion archive(s), "
        "%d platform(s), manifest sha256 %s",
        ", ".join(str(path.relative_to(Path(app.srcdir))) for path in summary["written"]),
        summary["artefacts"],
        summary["companions"],
        summary["platforms"],
        summary["digest"],
    )


#
# Phase 06 unit 7: the Comet parameter reference (R-DOC-04), generated the same
# way. The curated parameter metadata is one JSON file in cometgui-params-comet,
# read by the Java schema (MetadataLoader) and by scripts/cometparams.py, so the
# page and the GUI cannot silently diverge. The page
# reference/comet_parameters_generated.rst keeps a short hand-written
# introduction and pulls the fragment in with `.. include::`.
#
# Two things this handler does that the generator cannot do for itself:
#   * it deletes the previous build's fragment first, so a generator that
#     returns without writing cannot pass on yesterday's file; and
#   * it counts the entries in what was written, against the parameter names it
#     reads from the metadata with its own json.load -- exactly one entry per
#     modelled parameter, or the build fails. A generator whose own coverage
#     check was broken is still caught here.


def _generate_comet_parameter_reference(app):
    """builder-inited handler: write docs/_generated/comet-parameters.rsti or fail the build."""
    root = _project_root(_CONF_DIR)
    if root is None:
        raise ExtensionError(
            f"cometparams: no project root at or above {_CONF_DIR} (looked for a directory "
            "holding both specification.rst and phases/). The Comet parameter metadata "
            "cannot be found, so the parameter reference (R-DOC-04) cannot be generated."
        )
    scripts_dir = str(root / "scripts")
    if scripts_dir not in sys.path:
        sys.path.insert(0, scripts_dir)
    try:
        import cometparams
    except ImportError as error:  # pragma: no cover - environment failure
        raise ExtensionError(
            f"cometparams: cannot import the generator from {scripts_dir}: {error}"
        ) from None

    out_dir = Path(app.srcdir) / cometparams.OUTPUT_RELATIVE_DIR
    target = out_dir / cometparams.FRAGMENT_FILE
    if target.exists():
        target.unlink()
    try:
        summary = cometparams.generate(root, out_dir)
    except cometparams.CometParamsError as error:
        raise ExtensionError(
            "cometparams: the Comet parameter metadata was rejected, so the documentation "
            "build fails rather than publishing a parameter reference built from it "
            f"(R-DOC-04).\n\n{error}\n\n"
            f"Fix {cometparams.METADATA_RELATIVE_PATH.as_posix()} (or the presets beside it), "
            "or scripts/cometparams.py, and run `python3 scripts/cometparams.py --check`."
        ) from None

    # Exit code 0 proves nothing, and neither does "no exception": read the file.
    if not target.is_file() or target.stat().st_size == 0:
        raise ExtensionError(
            f"cometparams: the generator returned without writing {target} (or wrote it "
            "empty). The parameter reference would be missing from the published "
            "documentation, so the build fails."
        )
    import json
    import re

    names = [
        parameter["name"]
        for parameter in json.loads(
            (root / cometparams.METADATA_RELATIVE_PATH).read_text(encoding="utf-8")
        )["parameters"]
    ]
    rendered = re.findall(
        r"^\.\. _comet-param-([A-Za-z0-9_]+):$", target.read_text(encoding="utf-8"), re.M
    )
    if sorted(rendered) != sorted(names):
        missing = sorted(set(names) - set(rendered))
        extra = sorted(set(rendered) - set(names))
        duplicated = sorted({name for name in rendered if rendered.count(name) > 1})
        raise ExtensionError(
            f"cometparams: {target} holds {len(rendered)} parameter entries, but the metadata "
            f"models {len(names)} parameters: missing {missing}, duplicated {duplicated}, not "
            f"modelled {extra}. R-DOC-04 requires exactly one entry per modelled parameter."
        )
    _LOGGER.info(
        "[cometparams] wrote %s: %d parameter entries = %d modelled parameters, "
        "%d internal, for Comet %s; %d preset(s); metadata sha256 %s",
        target.relative_to(Path(app.srcdir)),
        len(rendered),
        len(names),
        summary["internal"],
        ", ".join(summary["releases"]),
        summary["presets"],
        summary["metadata_sha256"],
    )


def setup(app):
    # The link check's one-request-per-target extension (see "Link check" above).
    # It acts only under the linkcheck builder.  In a copy of the tree without
    # it (a gate's partial sandbox) it is not loaded; nightly-linkcheck.sh, which
    # requires its summary line, refuses a link check run without it.
    root = _project_root(_CONF_DIR)
    if root is not None and (root / "scripts" / "linkcheck_once.py").is_file():
        scripts_dir = str(root / "scripts")
        if scripts_dir not in sys.path:
            sys.path.insert(0, scripts_dir)
        app.setup_extension("linkcheck_once")
    app.connect("builder-inited", _generate_traceability_report)
    app.connect("builder-inited", _generate_tool_matrix)
    app.connect("builder-inited", _generate_comet_parameter_reference)
    return {
        "version": "1.0",
        "parallel_read_safe": True,
        "parallel_write_safe": True,
    }
