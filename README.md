# MyLoanPal



\# MyLoanPal



A Java text-based app that links everyday income and expense tracking to

education loan repayment, with a virtual pet that reacts to the student's habits.

Team Ctrl Ssss, WIX1002 OCC 13, FOP Hackathon Track 8.



\## How to run



1\. Open the project in NetBeans (File > Open Project) and run `myloanpal.Main`.

&#x20;  Any Java IDE works. JDK 17 or newer is recommended.

2\. Data files are in the `data` folder. Preset demo data is included.



\## AI setup (optional)



The AI features (pet conversation and repayment advice) need an API key.

The program works without one and shows preset messages instead.



1\. Copy `config.example.txt` and rename the copy to `config.txt`

&#x20;  (keep it in the project root, next to `build.xml`).

2\. Open `config.txt` and replace `put-your-key-here` with your own API key,

&#x20;  so the file contains one line: `API\_KEY=your-key`

3\. Run the program. If the key is valid and the internet is available,

&#x20;  the pet replies with AI text.



The key is read only from `config.txt`. This file is listed in `.gitignore`,

so a real key is never uploaded to GitHub.



All AI requests go through `AIHelper.ask(String prompt)`. The endpoint and model

name are constants at the top of `AIHelper.java`.



\## What happens when AI is not available



If the key is missing, wrong, or there is no internet connection, `AIHelper`

throws `AIServiceException`. The program catches it, uses the pet's preset

lines, and every other feature keeps working.



Every AI reply shown to a user is appended to `data/ai\_log.txt`.

