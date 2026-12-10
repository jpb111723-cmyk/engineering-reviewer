RECALL BANK - final package (Android)

TO BUILD THE APK
1. In your GitHub repo, replace/add: index.html, package.json, capacitor.config.json, debug.keystore
2. Put build-apk.yml at .github/workflows/build-apk.yml (or paste build-apk.yml.txt into it)
3. Actions tab -> Build Android APK -> Run workflow -> download the APK from Artifacts
   (question-packs and native-source are for reference; they are not needed in the repo)

NEW IN THIS VERSION
- Notes: a note on every question (exam, review, statistics, My Questions). Included in backups.
- Search: the Search button opens the question's search results in Chrome's half-screen sheet.
  The sheet needs a small piece of native Android code (native-source/*.java). The workflow adds it
  automatically. If the build ever fails on the step "Add the search-window plugin", the Search button
  is the only thing affected: send the error text from that red step.
- Settings: Customize -> Search window (engine, sheet height, include answer choices).
- Equation helper in notes: symbol/Greek/superscript/unit keys, templates with fill-in blanks, and typing
  shortcuts (x^2 -> x2 superscript, H_2O -> subscript, \alpha -> alpha, -> -> arrow, <= -> less-or-equal).
  Switch auto-convert on/off in the note editor or Customize -> Notes.

TO LOAD THE QUESTIONS
Open the app -> import the files in question-packs (pipe.txt, mdmsp.txt, meebes.txt).

UPGRADING
Install over the previous version (same signing key). Questions, IDs, progress and notes are kept.
