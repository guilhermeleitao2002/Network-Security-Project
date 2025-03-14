#!/bin/bash

## Flush tables
sudo iptables -F

## INPUT chain
# Allow loopback traffic
sudo iptables -A INPUT -s 127.0.0.1 -d 127.0.0.1 -j ACCEPT
# Allow incoming traffic from DB as long as the connection is ESTABLISHED
# This implies that the backend must always initiate the conversation with the DB
sudo iptables -A INPUT -p tcp -s 192.168.3.1 -d 192.168.2.1 -m state --state ESTABLISHED,RELATED -j ACCEPT
# Allow incoming traffic to port 8443 (Default for HTTPS)
# This will be used for initial client authentication
sudo iptables -A INPUT -p tcp -d 192.168.2.1 --dport 8443 -j ACCEPT
# Reject everything else - send back an ICMP "unreachable" message
sudo iptables -A INPUT -j REJECT

## OUTPUT chain
# Allow loopback traffic
sudo iptables -A OUTPUT -s 127.0.0.1 -d 127.0.0.1 -j ACCEPT
# Allow outgoing traffic to the internet from port 8443 (HTTPS)
# The connection must be ESTABLISHED first
sudo iptables -A OUTPUT -p tcp -s 192.168.2.1 --sport 8443 -m state --state ESTABLISHED,RELATED -j ACCEPT
# Allow outgoing traffic to the DB on port 5432 (Default for PostgreSQL)
sudo iptables -A OUTPUT -p tcp -s 192.168.2.1 -d 192.168.3.1 --dport 5432 -j ACCEPT
# Reject everything else
sudo iptables -A OUTPUT -j REJECT

# Save rulesw
sudo iptables-save | sudo tee /etc/iptables/rules.v4
