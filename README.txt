LICENSE:
========
Chunky is Copyright 2010-2012 Jesper Öqvist

Permission to modify and redistribute is granted under the terms of
the GPLv3 license (see the file LICENSE.txt).

Chunky uses the library JOCL.
JOCL is covered by the MIT/X11 license (see the file JOCL.txt)

Chunky uses the MWC64X RNG by David Thomas.
See the MWC64X license in the file MWC64X.txt

BUILDING:
=========
There is an Apache Ant script provided with Chunky that can be used to build
the project. The default target will compile the code. To build a jar file use
the jar or release targets.

RUNNING:
========
Chunky uses a lot of memory. In order to give Chunky extra memory to work with
you can run Chunky from the command line with for example

java -jar Chunky.jar -Xmx4g -Xms512m

This will start with 512 MiB minimum heap size and 4 GiB maximum.

ADDITIONAL INFORMATION
======================

More information about Chunky, including a short getting started guide and
rendering tips are available at the Chunky Wiki:

http://chunky.llbit.se/