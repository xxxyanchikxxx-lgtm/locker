[app]
title = Locker
package.name = locker
package.domain = org.dj
source.dir = .
source.include_exts = py,png,jpg,kv,atlas,ttf,mp3,ogg,wav
version = 0.1

requirements = python3,kivy,pyjnius

android.permissions = SYSTEM_ALERT_WINDOW,FOREGROUND_SERVICE,WAKE_LOCK,RECEIVE_BOOT_COMPLETED,POST_NOTIFICATIONS,READ_EXTERNAL_STORAGE,WRITE_EXTERNAL_STORAGE,MANAGE_EXTERNAL_STORAGE

android.api = 31
android.minapi = 24
android.arch = arm64-v8a,armeabi-v7a

[buildozer]
log_level = 2
warn_on_root = 0
