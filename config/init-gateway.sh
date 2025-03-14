#!/bin/bash

# Change interface configuration
sudo echo "
# This file describes the network interfaces available on your system
# and how to activate them. For more information, see interfaces(5).

source /etc/network/interfaces.d/*

# The loopback network interface
auto lo eth0 eth1 eth2
iface lo inet loopback

# sw-clients interface
iface eth0 inet static
    address 192.168.1.254
    netmask 255.255.255.0

# sw-backend interface
iface eth1 inet static
    address 192.168.2.254
    netmask 255.255.255.0

# sw-db interface
iface eth2 inet static
    address 192.168.3.254
    netmask 255.255.255.0
" > /etc/network/interfaces

# Restart the machine to apply changes
reboot
