#!/bin/sh
java -Xms2048m -Xmx4096m -jar -Dspring.profiles.active=$SPRING_PROFILES_ACTIVE /target/matching-app-service-0.0.1-SNAPSHOT.jar
