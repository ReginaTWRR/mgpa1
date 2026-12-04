# Mobile Game Programming Assignment 1
By Eldrick and Regina  
README last updated on 3rd December 2026  
[Official Github Link](https://github.com/ReginaTWRR/mgpa1)

## Description
We made a utility app for fans and players of the video game Geometry Dash. The hardest levels in the game are classified as "Extreme Demons". The Community came together to create a website to rank every rated extreme demon accoriding to difficulty. Our app displays useful information for those who enjoy tracking the status and statistics for all of the rated Exreme Demons in the game, as well as a mini-game which tests the users knowledge of the ranked demons.


## How to Build the APK
Inside of android studio, locate Build. Hover over Generate App Bundles or APKs. Click on Generate APKs. Click locate when it finishes. The APK should be inside app\build\outputs\apk\debug\app-debug.apk.
## How to Install the APK from Windows
### 1 
After generating the APK, you can install the app onto your phone from Windows. Connect your phone to your computer via a USB cable.

![Build APK](/screenshots/instructions/BuildAPK.webp "Build APK")  
![APK File Path](/screenshots/instructions/APKFilePath.webp "APK File Path")

### 2
Open PowerShell from the folder that holds the APK.

### 3(Optional)
To check if your phone is properly connected, you can run this command in powershell:& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
The phone should be listed as device. If it says unauthorised, accept the prompt on your phone.

![Powershell Devices](/screenshots/instructions/PowershellDevices.webp "Powershell Devices")

### 4
To install the APK, run the command:& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r app-debug.apk

![Powershell Install Success](/screenshots/instructions/PowershellInstallSuccess.webp "Powershell Install Success")

## How to Install the APK from your phone
### 1
To install the APK from your phone, upload the APK file onto Google Drive or a file sharing service that you can access from your phone.

![APK Google Drive](/screenshots/instructions/APKGoogleDrive.webp "APK Google Drive")

### 2
After it is uploaded, download the APK from your phone and allow the service to install unknown apps.

### 3
Afterwards, you should have the app downloaded onto your phone.

![App Phone](/screenshots/instructions/AppPhone.webp "App Phone")

## Sections
### Home
The Home Section is the first thing that a user sees upon opening the app. It includes a search bar to search through the demon list, a random Demon, and a navigation button for users to access the Higher Lower Game directly. Users can use the search bar to browse the entire Demon List and press on a result to see it in the Demon List Section. Additionally, a "WATCH GAMEPLAY" button allows the user to watch a Youtube video of the game being played.

![Home Section](/screenshots/app/DarkModeHomePage.webp "Home Section")

### Demon List
The Demon List Section displays all of the rated Extreme Demons that the AREDL team has discussed and ranked, including those that are pending to be ranked. Pressing on a Demon expands it to display more information on it, such as its description, thumbnail, and tags. The publisher, verifier, and creators involved in the Demon are also displayed.

![Demon List Section](screenshots/app/DarkModeDemonList.webp "Demon List Section")
![Demon List Section](screenshots/app/LightModeDemonList.webp "Demon List Section")

### Games
The Games Section is a place in the app where users can play mini-games regarding the Demons. As of now, there is only one game available for users to play, Higher or Lower.

#### Higher or Lower
Higher or Lower picks 2 Demons from the list at random and tests users on whether one is ranked higher or lower than the other. A cumulative streak tracks the number of correct guesses that the user makes, and the game ends when the user makes a wrong guess.

[Higher Lower Game](screenshots/app/HigherLowerGameDemo.gif)

### Login
The Login Section allows users to login to the app, thereby saving their information to be transferred to other devices.
As of now, logging in has no back-end implementation.

![Login Section](screenshots/app/DarkModeUserProfile.webp "Login Section")

## Task Breakdown
We broke up our tasks and grouped them into phases. Prototype, Vertical Slice and Alpha.
### Prototype
*Eldrick*
- Designed the navigation bar and page layout
- Demon List Section: Designed UI
- Implemented the navigation bar
- Made the API calls to connect to the AREDL API for data fetching
- Games Section: Implemented rendering of the UI for the Higher Lower Game
- Login Section: Implemented user login

*Regina*
- Created the class template for a section
- Implemented the 4 sections
- Demon List Section: Wrote a reusable Composable function to render each Demon List card
- Home Section: Implemented a button in the Home Section to go to the Higher Lower Game page
- Higher Lower Game: Wrote the gameplay logic for the Higher Lower Game

*Both*
- Demon List Section: Implemented rendering of the entire Demon List UI

### Vertical Slice
*Eldrick*
- Implemented the back button to exit the app when the user taps it twice in the Home Section
- Implemented the back button to return to the Home Section from other sections in the app
- Wrote the template and default implementations for error handling
- Implemented error handling for cases 400, 404, 408, 410, and 511

![404 Error](screenshots/app/LightMode404Error.webp "404 Error")

- Designed error card UI
- Demon List Section: Implemented the clickable to expand a Demon List card

*Regina*
- Home Section: Designed and created UI for the Home Section
- Higher Lower Game: Implemented the back button within the game
- Home Section: Implemented back-end of the Home Section
- Implemented error handling for cases 423, 429, 500, 502, and 504
- Demon List Section: Designed and create the Demon description card

### Alpha
*Eldrick*
- Login Section: Implemented a profile page after the user logs in successfully
- Implemented loading screens and UI to be displayed while the app loads

*Regina*
- Higher Lower Game: Polished choice panel UI
- Higher Lower Game: Added a lose screen
- Higher Lower Game: Added animations

### Bug Fixes, Extra Implementations, & QOL Refinements
*Eldrick*
- Login Section: Refined input validation
- Demon List Section: Optimised scrolling to the expanded level by using scrollToItem instead of animateScrollToItem
- Demon List Section: Added scroll bar

![Scroll Wheel](screenshots/app/LightModeScrollWheel.gif)

- Demon List Section: Accounted for legacy and pending levels
- Updated API handler to account for timeouts

![Timeout Handling](screenshots/app/LightModeTimeoutHandling.webp "Timeout Handling")
![Timeout Error Handling](screenshots/app/TimeOutErrorHandling.gif)

*Regina*
- Home Section: Unfocus the search bar when the user closes the keyboard
- Demon List Section: Polished UI
- Higher Lower Game: Users can no longer make a guess while an animation is playing
- Higher Lower Game: Added an exit button and back button implementation when the user has triggered the choice panel
- Higher Lower Game: Added a reset button to clear the streak and reset the game
- Login Section: Close the keyboard when the user swipes into another page while typing in the text field
- Home Section: Implemented a search bar results page
- Home Section: Updated search bar results page to follow Demon List Section's UI
- Home Section: Added a clear button to the search bar
- Higher Lower Game: Final streak is displayed correctly in the lose screen
- Higher Lower Game: Changed background color of streak tracker in light mode
- Higher Lower Game: Users can no longer reset the game while an animation is playing
- Games Section: Clicking the games tab button in the navigation bar while in a game brings the user back to the overview page
- Home Section: "PLAY" button starts the Higher Lower Game once the user is brought to the Games Section

*Both*
- Higher Lower Game: Added code checks to ensure that the randomised known and guess levels are different
- Demon List Section: If the user expands a card and goes to another section, the card should still be expanded when they return to the section
- Home Section: Fixed inconsistent text UI when using different devices

## Gen AI Acknowledgment
In this project, Generative AI Tools were used mainly to generate pseudo-code and implementation steps when approaching code tasks.

Tools used include:
- ChatGPT
- Claude
- Gemini

## Dependencies
### API
Our app uses the All Rated Extreme Demons List (AREDL) API to fetch data regarding the Demon List. This data is displayed in the Demon List section of our app with the purpose of giving users easy and mobile access to the list. We also use Youtube to get the image of each demons verification. We also rely on the AREDL's github thumnbnail repository.
Functions related to making API calls can be found in **API.kt**.

AREDL API Documentation:  
https://api.aredl.net/v2/docs#overview
