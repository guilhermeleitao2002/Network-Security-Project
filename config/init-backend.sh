#!/bin/bash

# Change interface configuration
sudo echo "
# This file describes the network interfaces available on your system
# and how to activate them. For more information, see interfaces(5).

source /etc/network/interfaces.d/*

# The loopback network interface
auto lo eth0
iface lo inet loopback


# sw-backend interface
iface eth0 inet static
    address 192.168.2.1
    netmask 255.255.255.0
    gateway 192.168.2.254
" > /etc/network/interfaces

# Add DNS entry for database
sudo echo "
192.168.3.1     database
" >> /etc/hosts

# Restart the machine to apply changes
reboot
