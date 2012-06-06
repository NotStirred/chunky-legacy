#!/bin/sh

if ant jar; then
    cd test
    #java -XX:+UnlockDiagnosticVMOptions \
    #    -XX:+PrintAssembly \
    #    -XX:CompileCommand=print,Octree.intersect \
    #java -XX:+PrintCompilation \
    java \
        -cp ../bin se.llbit.chunky.main.Chunky -texture terrain.png
fi

