#!/bin/bash

# Update and upgrade the system
sudo apt update && sudo apt upgrade -y

# Install packages
sudo apt install maven iptables-persistent openjdk-17-jdk postgresql -y

# Enable the netfilter-persistent service to start on boot
sudo systemctl enable netfilter-persistent

# Clone the repository - make sure you can access it
git clone git@github.com:tecnico-sec/A31-MessagIST.git

# Change to Java version 17
sudo update-alternatives --set java /usr/lib/jvm/java-17-openjdk-amd64/bin/java

# Compile and install the project
cd A31-MessagIST
mvn clean compile install
