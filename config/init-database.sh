#!/bin/bash

# Change interface configuration
sudo echo "
# This file describes the network interfaces available on your system
# and how to activate them. For more information, see interfaces(5).

source /etc/network/interfaces.d/*

# The loopback network interface
auto lo eth0
iface lo inet loopback

# sw-db interface
iface eth0 inet static
    address 192.168.3.1
    netmask 255.255.255.0
    gateway 192.168.3.254
" > /etc/network/interfaces

# Set up postgresql and the database
sudo systemctl start postgresql
sudo systemctl enable postgresql
sudo su -l postgres <<EOF

dropdb MessageIST
psql <<SQL

ALTER DATABASE postgres REFRESH COLLATION VERSION;
ALTER DATABASE template1 REFRESH COLLATION VERSION;
\q

SQL

createdb MessageIST
psql MessageIST <<SQL

ALTER USER postgres WITH PASSWORD 'postgres';
\q

SQL

EOF

# Add DB route to postgresql service
sudo echo "
listen_addresses = '192.168.3.1'
" >> /etc/postgresql/16/main/postgresql.conf

# Add Backend route
sudo echo "
host    MessageIST      postgres        192.168.2.1/32          md5
" >> /etc/postgresql/16/main/pg_hba.conf

# Restart the machine to apply changes
reboot
