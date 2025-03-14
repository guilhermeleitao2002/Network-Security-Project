#!/bin/bash

## Flush tables
sudo iptables -F

## INPUT chain
# Allow loopback traffic
sudo iptables -A INPUT -s 127.0.0.1 -d 127.0.0.1 -j ACCEPT
# Allow incoming traffic from backend on port 5432 (Default for PostgreSQL)
sudo iptables -A INPUT -p tcp -s 192.168.2.1 -d 192.168.3.1 --dport 5432 -j ACCEPT
# Reject everything else - send back an ICMP "unreachable" message
sudo iptables -A INPUT -j REJECT

## OUTPUT chain
# Allow loopback traffic
sudo iptables -A OUTPUT -s 127.0.0.1 -d 127.0.0.1 -j ACCEPT
# Allow outgoing traffic only to the backend
# The connection must be ESTABLISHED first
sudo iptables -A OUTPUT -p tcp -s 192.168.3.1 -d 192.168.2.1 -m state --state ESTABLISHED,RELATED -j ACCEPT
# Reject everything else
sudo iptables -A OUTPUT -j REJECT

# Save rules
sudo iptables-save | sudo tee /etc/iptables/rules.v4
