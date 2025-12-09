# Campus360

[![Android CI](https://github.com/bth-dipt-pa1469/h25-team15-campus360/actions/workflows/android.yml/badge.svg)](https://github.com/bth-dipt-pa1469/h25-team15-campus360/actions/workflows/android.yml)

## Introduction

Campus360 is a Android Application designed to help international students, new university attendees,
campus staff members those who need quick and reliable navigation throughout
the campus.

### The Main fatures of the App:

 * Search rooms by name/number.
 * Filter locations based on their type.
 * Explore more Places.
 * Save frequently vistied locations.
 * Access maps in poor network conditions.


## Architecture Overview


#### User persona

Ellyse Perry a 21 years old, she is an international student at BTH. She came from
abroad and she does not know about campus, she wants to know the location of
lecture halls and study areas, library etc. She wants a dependable way to get to
her classroom without getting lost, which has an option to search for classrooms
based on their numbers / names and get directions step by step. She expects
Campus 360 to provide clear navigation and ability to change the places she
frequently visits and also access the service areas. It helps her to feel confident
by using the app.

Ben Stokes a 40 years old, he is a lecturer and familiar with the university and
he frequently visits all the buildings. Ben needs an app that allows him to filter
rooms by categories. So he can access the rooms quickly when he has lecture
in different buildings. He wants to save the most visited lecture halls for quick
access. This app helps him to navigate the campus efficiently and reduce wrong
turns and long routes.



## User Stories

| **#** | **As a <type of user>** | **I want/need to <perform a task>**                                | **so that <achieve some goal>**                  | **Acceptance Criteria** |
| ----- | ----------------------- | ------------------------------------------------------------------ | ------------------------------------------------ | ----------------------- |
| US1   | As a user,              | I want to search for a lecture room by name or number,             | so that I can arrive on time without confusion.  |  - User types room name/number<br> - matching rooms appear <br> - the result shows the directions <br> - if nothing found, it shows "room not found"             |
| US2   | As a user,              | I want to filter locations based on their type,                    | so that I have an overview of all meeting rooms. | - User can choose a category. <br> - only matching rooms will be shown. <br> - User can remove the filter.              |
| US3   | As a user,              | I want visual navigation instructions for a location,              | so that I know in which direction I have to go.  | - When the user press the navigate button.<br> - The map shows the directions. <br> -  GPS is used to navigate the user in correct direction,By updating as they move.     |
| US4   | As a user,              | I want to explore points of interest like the library or cafeteria | so that I can experience campus life.            | - The app shows important places in the campus.<br> -  It has small description and navigation buttons. <br> -So that that the use can see more info or navigate to the place.                  |
| US5   | As a User,                 |I want to save frequently visited locations as favorites |  To quickly access them without searching again                                                    | - The user can tap on star to save the room.<br> - The saved rooms appear in the favorites. <br> - User can remove the favorites, By unstar them.                      |
| US6   | As a user                    | I want to access the campus map even without an internet connection                                                               | Navigate the campus when offline                                             |- Recent maps and rooms saves automatically.<br> - If the user has poor network, he can use them.                    |
| US7   | As a user                    | I want to switch the app to dark mode                                                               | Reduce eye strain and improve readability in low-lighte nvironments                                             |- User can turn dark mode on/off in settings. <br> - App changes theme immediately.                    |
| US8   | As a user                    | I want to browse a directory of campus services | Quickly find contact information and navigate to service locations                                             | - The app shows list of services.<br> - Each service shows the location, contact information. <br> - User can navigate to the service location or contact them via given contact info.                    |

## App’s Context & Data

### Context Diagram:

![App Workflow](images/Context_Image.png)

### What hardware is being targeted?

Platform: Android

Operating system: Android 8.0(Oreo)

Screen Size: 5.0 to 7.0

Network: Wifi/Cellular. It store the recent data to access in poor network
conditions

### What kind of data is collected by your app?
We are not collecting any data from the user. The only runtime data is
used is GPS(for finding the route)
### What is the source of that data?
User Input: Searches for the room

Local Database: building name, floor, Coordinates, etc,..
### What will be the lifecycle of the data?
Data stored locally on the phone

### Development Status

Track the development status of the app.

Use
[ ] for not implemented
[x] for implemented.

[ ] US1

[ ] US2

[ ] US3

[ ] US4

[ ] US5

[ ] US6

[ ] US7

[ ] US8

## How to Use

### Build

To generate an APK for campus360 app:

The required tools:

Android Studio,

Android SDK API 24 (Android 7.0) or higher

#### 1. Clone repository:

git clone 
```bash
https://github.com/bth-dipt-pa1469/h25-team15-campus360.git
cd campus360
```
#### 2. To build APK:

1. Using Android studio:
```bash
Build → Build Bundle(s) / APK(s) → Build APK(s)
```
2. Using gradle(debug build):
```bash
gradlew clean assembleDebug
```
APK will be available in this location
```bash
app/build/outputs/apk/debug/campus360.apk
```
### Test

```sh
./gradlew test --rerun-tasks
```

### Run

The campus360 app can be run on virtual device in Android studio or in physical device.

Run on virtual device:
1. Open Android studio.
2. Open Tools -> Device manager ->  add device -> create virtual device
4. Select any existing device.
5. Press Run to install and then launch the app on virtual device.

Run on physical device:
1. On your phone enable:
```bash
Settings->Developer options->USB debugging
```
2. Connect the device via USB to your PC.
3. Click Run in Android studio or install the APK manually with ADB:
```bash
adb install -r app/build/outputs/apk/debug/campus360.apk
```


## License

TODO: Add license and copyright notice. If you are not sure which license you should chose, have a look at [Choose a License](https://choosealicense.com).
