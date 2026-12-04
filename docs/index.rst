.. _cometgui-docs:

======================
CometGUI documentation
======================

CometGUI is a cross-platform desktop application that runs a complete
Comet |rarr| Percolator proteomics search workflow, installs every scientific
tool it needs by itself, and records a provenance trail strong enough to
reproduce a run later.

.. |rarr| unicode:: U+2192

If you are new to CometGUI, start with :doc:`installation` and
:doc:`getting_started`. What it cannot do in this release, and what to do
instead, is on :doc:`known_limitations`; what each platform supports is on
:doc:`platform_support`.

.. note::

   The user guide describes the application as built for this release; what
   the release contains is summarised on :doc:`release_notes`.

User guide
==========

.. toctree::
   :maxdepth: 2
   :caption: User guide

   installation
   getting_started
   workflow
   comet_parameters
   comet_parameter_presets
   variable_modifications
   decoys
   percolator
   results
   learned_feature_weights
   pdv
   limelight
   provenance
   tool_manager
   platform_support
   troubleshooting
   known_limitations
   faq
   citations
   release_notes

Reference
=========

Generated and hand-written reference material. The Comet parameter reference is
generated from the parameter schema (``R-DOC-04``) so that the documentation and
the GUI cannot silently diverge.

.. toctree::
   :maxdepth: 1
   :caption: Reference

   reference/comet_parameters_generated
   reference/percolator_options
   reference/project_format
   reference/provenance_format
   reference/command_examples

Developer documentation
=======================

.. toctree::
   :maxdepth: 2
   :caption: Developer

   developer/index
