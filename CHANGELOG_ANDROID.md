# Changelog (Android)

## [Unreleased]

### Added

- Add option to start navigation mode automatically

### Changed

- Raise minimum Android SDK from 23 to 24
- Change default alert distance in city from 600 m to 400 m

## [1.8.0] - 2026-08-23

### Added

- Add "Drone video control" and "Motorcycle unit" reporting options for traffic police
- Add platform filter (Android/iOS) to changelog screen
- Add "Don't show today" option to special event reminder dialog
- Add double overspeed detection (alert when exceeding speed limit within 150m of camera)

### Fixed

- Fix crash when in-app update is triggered while another update is already in progress
- Fix zoom to current location button not accounting for bearing in Default mode
- Fix duplicate voice notifications for camera alerts
- Fix voice notifications not playing after switching apps on Android Auto
- Fix voice notifications interrupted mid-playback on Android Auto
- Fix overspeed voice notification playing even when voice notifications are disabled

### Changed

- Only show special event reminder dialog between sunrise and sunset
- Add analytics tracking for in-app update errors
- Add error and empty state handling with retry in changelog screen

## [1.7.0] - 2026-07-14

### Added

- Dynamic map zoom depending on speed
- Add compass button to rotate map north when map is rotated
- Group cities by region with sticky headers in city selection list

### Fixed

- Fix map briefly rotating to north and resetting tilt when rotating screen during navigation
- Fix Apache HTTP legacy crash on Android 10 devices

### Changed

- Show markers as simple colored circles when map is zoomed far out, instead of detailed icons
- Update medium speed camera color
- Merge mobile cameras that are close to each other (within 300 m) into a single marker
- Dynamic map zoom that adjusts to the selected city's default zoom level
- Adjust map overlay depending on screen size

## [1.6.0] - 2026-06-27

### Added

- Add "Confirm" button in marker info dialog to quickly report that road events are still active

### Fixed

- Fix missing horizontal padding on title in marker info bottom sheet
- Fix list not scrolling to selected city when it is off-screen

### Changed

- Filter `Camera` alerts by road corridor: suppress alerts when user is on a parallel road (
  cross-track distance > 40 m
  from camera axis)
- Introduce compact navigation bar
- Add more speed limits for Mobile cameras
- Update city areas JSON
- Migrate alerts to `Media3` library

