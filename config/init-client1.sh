#!/bin/bash

# Change interface configuration
sudo echo "
# This file describes the network interfaces available on your system
# and how to activate them. For more information, see interfaces(5).

source /etc/network/interfaces.d/*

# The loopback network interface
auto lo eth0
iface lo inet loopback

# sw-clients interface
iface eth0 inet static
    address 192.168.1.1
    netmask 255.255.255.0
    gateway 192.168.1.254
" > /etc/network/interfaces

# Add DNS entry for backend
sudo echo "
192.168.2.1     backend
" >> /etc/hosts

# Restart the machine to apply changes
reboot
