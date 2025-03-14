#!/bin/bash

# Activate IP forwarding
sudo sysctl net.ipv4.ip_forward=1

## Flush tables
sudo iptables -F

## INPUT chain
# Allow loopback traffic
sudo iptables -A INPUT -s 127.0.0.1 -d 127.0.0.1 -j ACCEPT
# Reject everything else
sudo iptables -A INPUT -j REJECT

## FORWARD chain
# Allow outgoing traffic from the backend to the internet from port 8443 (HTTPS)
# The connection must be ESTABLISHED first
sudo iptables -A FORWARD -p tcp -s 192.168.2.1 --sport 8443 -m state --state ESTABLISHED,RELATED -j ACCEPT
# Allow incoming traffic to port 8443 to the backend (Default for HTTPS)
sudo iptables -A FORWARD -p tcp -d 192.168.2.1 --dport 8443 -j ACCEPT
# Allow traffic from the backend to the DB on port 5432 (Default for PostgreSQL)
sudo iptables -A FORWARD -p tcp -s 192.168.2.1 -d 192.168.3.1 --dport 5432 -j ACCEPT
# Allow traffic from the DB to the backend as long as the connection is ESTABLISHED first
sudo iptables -A FORWARD -p tcp -s 192.168.3.1 -d 192.168.2.1 -m state --state ESTABLISHED,RELATED -j ACCEPT
# Reject everything else
sudo iptables -A FORWARD -j REJECT

## OUTPUT chain
# Allow loopback traffic
sudo iptables -A OUTPUT -s 127.0.0.1 -d 127.0.0.1 -j ACCEPT
# Reject everything else
sudo iptables -A OUTPUT -j REJECT

# Save rules
sudo iptables-save | sudo tee /etc/iptables/rules.v4
sudo echo "net.ipv4.ip_forward=1" >> /etc/sysctl.d/sysctl.conf
