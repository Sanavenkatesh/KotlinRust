@echo off
setlocal

REM Build Rust library for Android
cd /d "%~dp0"

set "RUST_DIR=rust\calculator"
set "LIB_NAME=libcalculator.so"
set "JNI_LIBS_DIR=app\src\main\jniLibs"

REM Install cargo-ndk if not already installed
where cargo-ndk >nul 2>&1
if errorlevel 1 (
    echo Installing cargo-ndk...
    cargo install cargo-ndk
    if errorlevel 1 exit /b 1
)

REM Add Android targets
rustup target add aarch64-linux-android armv7-linux-androideabi x86_64-linux-android i686-linux-android
if errorlevel 1 exit /b 1

REM Build for all Android targets
echo Building Rust library for Android...
pushd "%RUST_DIR%"
if errorlevel 1 exit /b 1
cargo ndk -t arm64-v8a -t armeabi-v7a -t x86 -t x86_64 build --release
set "BUILD_EXIT=%errorlevel%"
popd
if not "%BUILD_EXIT%"=="0" exit /b %BUILD_EXIT%

REM Copy libraries to Android project
echo Copying libraries to Android project...
if not exist "%JNI_LIBS_DIR%\arm64-v8a" mkdir "%JNI_LIBS_DIR%\arm64-v8a"
if not exist "%JNI_LIBS_DIR%\armeabi-v7a" mkdir "%JNI_LIBS_DIR%\armeabi-v7a"
if not exist "%JNI_LIBS_DIR%\x86" mkdir "%JNI_LIBS_DIR%\x86"
if not exist "%JNI_LIBS_DIR%\x86_64" mkdir "%JNI_LIBS_DIR%\x86_64"

copy /y "%RUST_DIR%\target\aarch64-linux-android\release\%LIB_NAME%" "%JNI_LIBS_DIR%\arm64-v8a\" >nul || exit /b 1
copy /y "%RUST_DIR%\target\armv7-linux-androideabi\release\%LIB_NAME%" "%JNI_LIBS_DIR%\armeabi-v7a\" >nul || exit /b 1
copy /y "%RUST_DIR%\target\i686-linux-android\release\%LIB_NAME%" "%JNI_LIBS_DIR%\x86\" >nul || exit /b 1
copy /y "%RUST_DIR%\target\x86_64-linux-android\release\%LIB_NAME%" "%JNI_LIBS_DIR%\x86_64\" >nul || exit /b 1

echo Build complete!
endlocal
