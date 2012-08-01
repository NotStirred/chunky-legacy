#!/bin/sh

if ant jar; then
    #java -XX:+UnlockDiagnosticVMOptions \
    #    -XX:+PrintAssembly \
    #    -XX:CompileCommand=print,Octree.intersect \
    #java -XX:+PrintCompilation \
    java -jar build/Chunky.jar
fi

