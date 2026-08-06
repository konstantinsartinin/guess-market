#!/bin/bash

# clean up
rm -rf bin && mkdir bin

# run the app if compilation succeeded
if javac -d "bin/classes" -cp "lib/*" src/main/java/com/example/App.java; then
  echo "--- Running Application ---"
  java -cp "bin/classes:lib/*" com.example.App
else
  echo "Compilation failed."
fi
