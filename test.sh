#!/bin/sh

if ant build; then
    mkdir test
    cd test
    #java -XX:+UnlockDiagnosticVMOptions \
    #    -XX:+PrintAssembly \
    #    -XX:CompileCommand=print,Octree.intersect \
    #java -XX:+PrintCompilation \
    java \
        -cp ../bin se.llbit.chunky.main.Chunky
fi

