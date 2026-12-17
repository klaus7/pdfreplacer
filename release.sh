#!/usr/bin/env bash
# Switch to script directory
DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"
cd "${DIR}"

set -e # Stop on first non-null return value

# Maven settings file; it must contain a <server> with id "central" holding a
# Central Portal user token (https://central.sonatype.com/account).
settings="$1"

if [[ -z "$settings" ]]; then
    settings=~/.m2/ossrh.xml
fi

set -u # Stop on uninitialised variable
mvn="mvn -s $settings"

echo " * Perform unit tests..."
$mvn test

echo " * Prepare the release"
#$mvn --batch-mode release:prepare -Darguments="-DskipTests"
$mvn release:prepare -Darguments="-DskipTests"

echo " * Perform the release"
$mvn release:perform -Darguments="-DskipTests"
