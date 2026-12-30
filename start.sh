#!/bin/sh
# Starts the app inside the container, and reports a normal stop as a success.
#
# Why: the host asks an app to stop with a signal and expects exit code 0. Java always answers that signal with
# 143, even after a clean stop, and the host may take that for a crash. Every other code is passed on unchanged,
# so a real crash still looks like one.

# TieredStopAtLevel=1 trades some top speed for a quicker start, which suits a tenth of a processor.
# shellcheck disable=SC2086 # APP_MEMORY holds several options, so it has to be split into words.
java -XX:AOTCache=app.aot -XX:TieredStopAtLevel=1 $APP_MEMORY -jar app.jar &
app=$!

# The host's signal reaches only this script, so it has to be passed on to Java.
trap 'kill -TERM "$app"' TERM INT

wait "$app"
code=$?
# The signal ends the first wait early. Wait again, until Java has finished closing everything.
while kill -0 "$app" 2>/dev/null; do
    wait "$app"
    code=$?
done

if [ "$code" -eq 143 ]; then
    exit 0
fi
exit "$code"
