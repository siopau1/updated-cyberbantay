# CYBERBANTAY: SURVIVE THE NIGHT - CMSC 22 Final Project

## PROJECT INFORMATION

- **Course:** CMSC 22
- **University:** University of the Philippines Visayas
- **Instructor:** [Instructor name]
- **Submitted by:**
  1. Samantha Paula Ligasan
  2. Niño Esguerra
  3. Fitz Federick Abordo
  4. Ken Andrei Cabrera
  5. John Robert Roi Arceta

## PROJECT OVERVIEW

CyberBantay is a story-driven Java game that runs in its own window with a button-based, night-shift style GUI. You are a freshman BS Computer Science student staying in a dorm at UP Visayas in Miagao, and your CMSC 22 final project is due Friday. For five nights, *halimaw* (creatures from Philippine folklore, each one a real cyberattack) attack the dorm's devices from 12 AM to 5 AM. Buy defenses, decrypt their messages, and fix every breach. At 5 AM, you are safe until the next night. *Bantay* means "guard."

## TARGET DOMAIN

Cybersecurity, Network Defense, and Cryptography

## OBJECTIVES

1. Build a playable 5-night, story-based defense game in Java.
2. Teach six real cyberattacks and six defenses through descriptions and gameplay.
3. Implement three working ciphers (Caesar, Vigenère, XOR) and a Caesar cracker.
4. Apply two design patterns: Strategy and Factory.
5. Verify the rules and ciphers with JUnit 5 tests.

## THE HALIMAW

Each halimaw has one defense that weakens it and one correct fix.

| Halimaw | Real attack | Attacks | Defense (price) | Correct fix |
| --- | --- | --- | --- | --- |
| Tikbalink | Phishing | Gadgets | Training (PHP 600) | Change passwords |
| Kapreforce | Brute force | Wi-Fi Router | MFA (PHP 800) | Change passwords |
| Manananggalware | Malware | Gadgets | Antivirus (PHP 700) | Isolate the device |
| Mangkukulock | Ransomware | Laptop | Backups (PHP 1,000) | Restore from backup |
| SQLigbin | SQL injection | Laptop | Patching (PHP 900) | Patch (update) it |
| DDoSwende | DDoS | Wi-Fi Router | Firewall (PHP 1,200) | Block the traffic |

## SYSTEM FEATURES

1. **Story mode** - Five nights, Monday to Friday, each with its own story line.
2. **Night clock** - Attacks come hour by hour from 12:00 AM to 4:00 AM. At 5:00 AM the night ends.
3. **Defenses** - Buy one defense for each halimaw: Training, MFA, Antivirus, Backups, Patching and Firewall.
4. **Halimaw Guide** - A book with a picture card for each halimaw. Its page shows the real attack, the devices it attacks, what it does, how to beat it (defense, coded message, right fix), and in a game whether you own its defense. In a game it can be opened anytime: the Halimaw Guide button on the story, evening and night screens, the button in the coded-message window, or the G key. The night clock pauses while it is open, and during an attack it opens on that halimaw's page.
5. **Easy and Hard modes** - Different allowance and number of attacks.
6. **Strange messages** - Decrypt a message from the halimaw to halve tonight's main halimaw.
7. **Fix it right away** - When a halimaw gets in, pick the right fix: isolate, restore, change passwords, patch or block traffic.
8. **Game window** - A night-shift style GUI with buttons: a title screen, an evening shop, a security-monitor night screen with a big clock (12 AM to 5 AM), device cards with health bars, and an alert panel with fix buttons when a halimaw breaks in. Play in the terminal instead with `--console`.
9. **Cipher Toolkit** - Encrypt, decrypt, or crack a Caesar cipher by letter frequency.
10. **Save and load** - Continue a game later from `cyberbantay.sav`.
11. **Quit anytime** - Click Exit to Menu in the window, or type `q` at any question in the console version.

## INSTALLATION/REQUIREMENTS

- Java JDK 17 or newer
- No external libraries needed to play (JUnit 5 is only for tests)

## RUNNING THE PROGRAM

1. Windows: double-click `run.bat`.
2. macOS/Linux: open a terminal in this folder and run `sh run.sh`.
3. IntelliJ IDEA or VS Code: open the folder as a Maven project and run `cyberbantay.Main`.
4. The game opens in its own window. To play in the terminal instead, run it with the argument `--console`.
5. Tests: `mvn test`

## USER GUIDE

1. Choose **1) New game**, pick **Easy** or **Hard**, and press Enter for a random game (or type a seed to replay one).
2. **Evening:** buy a defense (1), check the dorm (2), read the Halimaw Guide (3), then press 0 to start the night.
3. **Message:** if a strange message appears, try a cipher and key from the hint, or use frequency analysis.
4. **12 AM to 4 AM:** each hour shows which halimaw were blocked and which got in. When one gets in, choose the right fix right away.
5. **5 AM:** the night ends and you are safe until the next evening.
6. Survive 5 nights. Choose **5) Save** during the evening to continue later.
7. Type **q** at any time to quit the game and go back to the main menu (it asks first, so you can say no).

## GAME RULES

| | Easy | Hard |
| --- | --- | --- |
| Allowance every night | PHP 1,000 | PHP 700 |
| Attacks per night | 3 on night 1, up to 7 on night 5 | 4 on night 1, up to 8 on night 5 |

- Each halimaw gets through **60%** of the time, or **20%** if you own its defense. A solved message halves the chance of tonight's main halimaw.
- When one gets in: the device loses 25 integrity and you lose **12 points**. The right fix repairs the device and gives back **6 points**.
- Score starts at 100.
- **Win:** survive all 5 nights. **Lose:** your laptop reaches 0 integrity or your score reaches 0.

## NOTES

- The same seed always produces the same attacks, which is useful for demos.
- Only one save slot (`cyberbantay.sav`) is used.

## EDUCATIONAL VALUE

1. Object-oriented design: abstraction, inheritance, polymorphism and encapsulation
2. Design patterns: Strategy and Factory
3. Six real cyberattacks and how to stop them
4. Matching each attack to the defense and the fix that stops it
5. Classical cryptography and frequency analysis
6. Unit testing with JUnit 5

## LIMITATIONS AND FUTURE ENHANCEMENTS

**Current limitations:**
1. Hours move on a timer step by step, not fully real time
2. One save slot
3. One dorm with seven devices
4. Three classical ciphers only

**Potential enhancements:**
1. Full graphical interface with buttons, pictures and a real-time clock
2. More places to defend (canteen, library, org office)
3. AES encryption for harder messages
4. High-score table

## LICENSE

Free for educational and demonstration purposes.

## PICTURE CREDITS

The halimaw pictures in `src/main/resources/cyberbantay/halimaw/` (tikbalang, kapre, manananggal, mangkukulam, sigbin, duwende) are artworks and photos by other people, found online, and are used here only for a class project. Credit the original artists, or replace the pictures with your own drawings, before sharing or publishing the game. If a picture file is missing, the game shows a simple built-in drawing instead.
