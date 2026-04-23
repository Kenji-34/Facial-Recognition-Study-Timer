**PLEASE READ**

**CAB302 Project Setup Guide**

**Important Note:** When you run the Java app without the Python server, the Study Timer
window will open but it will stay on "Waiting for human..." and the timer will not work.
This is expected. The app only fully works when the Python server is running at the same time.
If you just want to work on the UI and Java code, Part 1 is enough. If you want to test the
actual human detection and timer, you need to complete Part 2 as well.

**Part 1 - Getting the Java App Running (Required for everyone)**

**Step 1 - Download JavaFX**
Go to this link: https://gluonhq.com/products/javafx/
Scroll down until you see the download table. Change the version dropdown to 21,
make sure the OS is Windows and architecture is x64, and the type is SDK. Click Download.
Once downloaded, go to your Downloads folder and right click the ZIP file and click "Extract All".
Extract it somewhere easy to find like directly to your C drive so the path is C:\javafx-sdk-21.0.11

**Step 2 - Add JavaFX to IntelliJ**
Open the CAB302 project in IntelliJ. At the top click File, then click Project Structure. On the left side click Libraries. At the top of the middle panel click the plus button. Select Java from the dropdown. A file browser will open - navigate to wherever you extracted JavaFX and go into the lib folder inside it, for example C:\javafx-sdk-21.0.11\javafx-sdk-21.0.11\lib. Click OK. A popup will say "Choose Categories of Selected Files" - select Classes and click OK. Click Apply then OK.
Step 3 - Set Up Run Configuration
At the top of IntelliJ click Run, then click Edit Configurations. Click the plus button in the top left and select Application. Change the Name field from "Unnamed" to StudyTimer. Click the Main class field and type Main. Click Modify options and select Add VM options. In the VM options box that appears paste this, but change the path to match wherever you extracted JavaFX on your computer:
--module-path "C:\javafx-sdk-21.0.11\javafx-sdk-21.0.11\lib" --add-modules javafx.controls,javafx.fxml
Click Apply then OK.

**Step 4 - Run the App**
Make sure StudyTimer is selected in the dropdown at the top of IntelliJ next
to the play button. Click the green play button. The Study Timer window should
open. It will show "Waiting for human..." which is normal if you have not set up
the Python server yet.

**Part 2 - Getting Human Detection Working (Optional, only needed to test the full app)**

**Step 1 - Install Python**
Go to this link: https://www.python.org/downloads/release/python-3119/
Scroll down and click "Windows installer (64-bit)" to download it. Run the installer.
On the first screen of the installer, make sure you tick the checkbox that says "Add
Python to PATH" at the bottom before clicking Install Now. This is very important and the
detection will not work without it.

**Step 2 - Install Required Python Packages**
Open PowerShell by pressing the Windows key, typing PowerShell, and pressing Enter.

Run these commands one at a time:
pip install ultralytics
pip install flask
pip install opencv-python
Wait for each one to finish before running the next.

**Step 3 - Run the Python Server**
Every time you want to use the human detection feature, you
need to start the Python server first before launching the Java app.
Open PowerShell and run:
cd C:\Users\YourName\IdeaProjects\CAB302-Project
python python/server.py
Replace YourName with your actual Windows username.
Wait until you see a line that says "Running on http://127.0.0.1:5000" before moving on.

**Step 4 - Launch the Java App**
Go back to IntelliJ and click the green play button to run the StudyTimer.
Once the window opens, sit in front of your webcam and within a few seconds the
status should change to "Human detected - timer running" and the timer will start counting.
To stop everything when you are done, press Ctrl+C in the PowerShell window to
stop the Python server, and click the red square stop button in IntelliJ to stop the Java app.