#!/bin/sh

ant clean jar && (cd test; java -cp ../bin se.llbit.chunky.main.Chunky -watermark -texture terrain.png)

