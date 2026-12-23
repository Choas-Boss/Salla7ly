# Salla7ly — Java Swing client (technician area)

Mock of the technician screens from the Figma file, built as a normal Java
project so it can go on a branch as `gui/` next to the .NET backend.

No API calls anywhere yet. Every screen runs on dummy data and says so.

## Screens in this batch

| Screen | Figma frame | What works |
| --- | --- | --- |
| لوحة الفني — الطلبات الواردة | `13 · /pro` | «ابعت عرضك» opens the emergency offer form; «التفاصيل» shows the request and offers to quote it |
| ابعت عرض سعر | `P02 · Send a quote` | Price / arrival / note, live total, validation, mock submit |
| ابعت عرض طوارئ | `P03 · Emergency quote` | Same form, emergency skin (red card, arrival time first) |
| الملف الشخصي | `12 · /onboarding/profile` | Step 1 of 6, editable name and bio, sample specialties and rating, «حفظ وكمل» continues to the documents step |
| رفع المستندات | `12 · /onboarding/documents` | Step 4 of 6, three documents with the design's status chips; clicking a chip picks a local file and marks that row «مختار محليًا · مش مرفوع», the status chip does not change |

`عروضي` and `شغلي والأرباح` are **not** in the technician assignment in the
team plan, so they are not built; the nav says that instead of pretending.

## What is mock only

- No HTTP client, no JWT, no persistence. Submitting an offer shows what would
  be sent and says the API is not wired.
- Picking a document opens `JFileChooser` and records the file name in memory
  only. Nothing is uploaded and nothing is written to disk.
- The document statuses (مقبول / تحت المراجعة / مرفوض) are the design's sample
  values. A local pick never changes them; it only adds the «مختار محليًا ·
  مش مرفوع» marker.
- The specialties, the 4.9 rating and the completed-jobs count on the profile
  are sample values, marked as such on the screen.
- «التفاصيل» opens a summary dialog: the design has no request-details screen.

## Run it

Needs a JDK 9+ to build (the build targets Java 8, so any Java 8+ runtime runs the jar).

```bash
./build.sh          # compiles src/ into out/
./run.sh            # starts the app
```

Windows: `build.bat` then `run.bat`.

Checks and screenshots without a display:

```bash
java -cp out sal7ly.ui.screens.SelfTest        # 18 checks: form validation, wiring, profile and documents state
java -cp out sal7ly.Shot dashboard.png quote.png emergency.png profile.png documents.png documents-picked.png
```

## Layout of the code

```
src/sal7ly/
  App.java              window, page composition, navigation, screen wiring
  Shot.java             renders the screens to PNG for review
  ui/Theme.java         colours, type, radii, and the design->screen scale
  ui/Ui.java            RTL text, rounded boxes, small icons
  ui/components/        FlatButton, Pill, RoundPanel, TopNav, Footer, StepCard, Logo
  ui/screens/           DashboardScreen, QuoteScreen, ProfileScreen, DocumentsScreen, SelfTest
fonts/                  IBM Plex Sans Arabic (SIL Open Font License)
assets/logo.png         the صلحلي wordmark, baked from the team's SVG
```

`.gitignore` here keeps `out/` and `*.jar` out of the commit; the repository's
own ignore file is not touched.

## Design fidelity

Colours, type sizes, spacing and every string come from the Figma frames, so
the screens line up with the design at 1440x1024. The app scales that whole
canvas to fit the window, so a 1366x768 laptop shows the same layout smaller.

Known gaps versus the design:
- the wordmark is the team's own SVG baked to a PNG at 4x (assets/logo.png), drawn
  at the design's 75x24 slot in the header and the footer. There is no SVG library
  and no network call at runtime; the vector source can be swapped in later;
- only the bell and the warning triangle are drawn as icons;
- the design has no "request details" screen, so «التفاصيل» shows a summary
  dialog and says the full screen does not exist yet;
- the profile and documents frames in the design are drawn inside the customer
  site chrome (سارة محمود، مدينة السادات). These are the technician's own
  steps, so they use the technician header and nav (م. أحمد عبد الرحمن) and
  keep the design's step card and progress rail. This is an adaptation, not a
  copy of those two frames.
- the team plan asks the technician profile for specialties and ratings, but the
  design only shows those numbers on the public profile frame
  (`14 · /providers/:id`: موثّق · 4.9، 42 تقييم، 138 شغلانة، سابقة الأعمال). They
  are shown here as sample values on a second card, marked as sample on screen.
- the design's ★ glyph is not in IBM Plex Sans Arabic, so the rating reads
  «4.9 من 5» instead of «4.9 ★».
