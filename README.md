# Splatnet-3-Gear-Notifier

### Project Goal

The goal of this project is to create a Java application that automatically checks the Splatnet 3 shop for specific gear that users want. When the gear becomes available, the program sends an email notification. This saves users time by eliminating the need to constantly check the shop manually.
<br>
<br>

## How to use
https://docs.google.com/document/d/1N6r4-84MJfeJQZlIAtifyfkA36nIEvtfUdXfZCNkS2o/edit?usp=sharing

### Demo
https://youtu.be/7ut7ggeOWHA
<br>
<br>

## MVP Scope

The Minimum Viable Product (MVP) will include the following features:

A Java program that retrieves shop inventory from the Splatnet 3 shop data published by Splatoon3.ink.
A way for users to choose which gear they want to be notified about (notification rules made of a gear type, a specific gear piece or any gear, and a main ability, up to 100 rules).
A JSON file to save the user's notification rules.
A system that compares available shop gear with the user's saved preferences.
An email notification system that alerts users when wanted gear appears.
Automatic shop checking every 4 hours, 2 minutes after the shop updates.
<br>
<br>

## Future Ideas
- [x] MVP
- [x] Add a notification history so users can see previously found gear.
- [ ] Add filters to sort gear by brand, or stars. OR a list of gear and abilities
- [ ] Add the ability to set a time for notifications to happen at.
- [ ] Allow users to create accounts and save their gear preferences.
- [ ] Make a webpage or easier way to run the code without the terminal.
<br>


## Tech Stack


### Programming Languages
**Java** (version 11 or newer) – Used to build the application and handle the shop-checking process.


### Libraries and Packages - Depedencies

**Splatoon3.ink** – Publishes the current Splatnet 3 shop inventory as JSON at https://splatoon3.ink/data/gear.json. Splatnet 3 itself has no public API.
**Java HTTP Client (java.net.http)** – Sends requests to retrieve shop information from Splatoon3.ink.
**Gson** – Reads and organizes JSON data received from Splatoon3.ink.
**Maven** – Builds the project and downloads its libraries.
**Jakarta Mail** – Sends email notifications when wanted gear is found.
**JSON files** – Store the user's notification rules and the list of gear that has already been emailed.


## Current Status
I've currently made the MVP; future features will be added very slowly.


## Data Source and Credit
Shop data comes from [Splatoon3.ink](https://splatoon3.ink) by Matt Isenhower, which publishes current SplatNet gear as a JSON file.
