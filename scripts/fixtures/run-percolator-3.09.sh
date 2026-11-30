#!/bin/sh
# Percolator 3.09.0 on this Debian 12 host (glibc 2.36).
#
# The upstream 3.09 .deb binary does NOT load here: it needs GLIBC_2.38 and
# libboost_filesystem.so.1.83.0, and the package ships neither.  The upstream
# .rpm binary needs only GLIBC_2.14/GLIBCXX_3.4.21 but hard-links
# libboost_filesystem.so.1.66.0 and libboost_system.so.1.66.0, which it also
# does not ship.  Those two .so files were extracted (with
# scripts/feasibility/extract_rpm.py, no root, nothing installed on the host)
# from the CentOS 8.5.2111 AppStream packages
#   boost-filesystem-1.66.0-10.el8.x86_64.rpm
#   boost-system-1.66.0-10.el8.x86_64.rpm
# and live in ./deps/usr/lib64.  Boost is under the Boost Software License 1.0
# (deps/usr/share/licenses/*/LICENSE_1_0.txt).
#
# Shipping Boost with the product is NOT decided here -- it is part of D-003.
here=$(cd "$(dirname "$0")" && pwd)
LD_LIBRARY_PATH="$here/deps/usr/lib64${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}" \
  exec "$here/linux-x86_64-from-rpm/usr/bin/percolator" "$@"
