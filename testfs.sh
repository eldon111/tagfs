#!/bin/sh

mkdir ./mnt
mkdir ./files

rm -r ./files/*

mkdir ./mnt/t1
mkdir ./mnt/t2
mkdir ./mnt/t3
mkdir ./mnt/t4
mkdir ./mnt/t5
mkdir ./mnt/t6
echo f1 > ./mnt/f1
echo f2 > ./mnt/f2
echo f3 > ./mnt/f3
echo f4 > ./mnt/f4
echo f5 > ./mnt/f5
echo f6 > ./mnt/f6
echo f7 > ./mnt/f7
cp ./mnt/f1 ./mnt/t1
cp ./mnt/f1 ./mnt/t2
ls ./mnt/???