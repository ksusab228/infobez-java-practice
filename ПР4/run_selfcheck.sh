#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out src/ru/edu/pr01/OrderCalculator.java src/ru/edu/pr01/SelfCheck.java
java -cp out ru.edu.pr01.SelfCheck
