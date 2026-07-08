FROM ubuntu:latest
LABEL authors="hasaranga"

ENTRYPOINT ["top", "-b"]