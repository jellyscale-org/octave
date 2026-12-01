# 018: picture and sound tests on the Shield

**Platform: Android TV.** Part of stage 0 in [018](018-android-tv.md), repeated through the app at stages C and D. Tracked in octave#407. No test here has been run.

## Before any test

| Needed | State |
|---|---|
| Player library (octave#410) | **Every test needs it.** Playing a file in another app would test the TV and receiver, not Octave. Built through slice 5c: original files, tracks, speed, picture and sound facts, HDR and Dolby Vision named only when the display reports them, frame-rate matching, passed-through sound decoded at other speeds. Nothing in it is proven on a TV |
| A test screen that plays a local file and shows what the player reports | Built: the [format lab](../../android/app-tv/README.md#format-lab), a signed, non-debuggable build that is never part of a release. Run on an emulator only (1080p, 60 Hz only, no HDR, no passthrough, no AC-3 or DTS decoder), where the facts matched `ffprobe` or read "Unknown". Not yet run on a TV |
| Decoder, video format, picture size, Dolby Vision profile and audio output in the app (#410) | Reported by the player and shown by the lab, live. Gaps: the frame rate of an MKV file reads "Unknown"; AAC whose channel layout is written as a program config element reads 0 channels; Atmos is named only for Dolby Digital Plus that Media3 marks as such, as in MP4 (TrueHD, DTS and Matroska's Dolby Digital Plus read "Unknown") |
| Frame-rate switching (test 11) | The player asks the display for the film's rate (from Android 12 even when the switch is not seamless, within the viewer's setting) and clears it on pause, end, failure and leaving. Its own note says Android 11, which the Shield may run, may need the window's display mode instead: whether the Shield switches is unverified |
| Signing key, kept outside every copy of the code | You pointed to an existing release key (recorded on octave#407); unverified by this build |
| **Your word for that run** | Asked before every run; see below |
| Network or USB debugging on the Shield | A setting change, and yours to make: no agent turns it on. Turn it off afterwards if you wish |

## Using the Shield

- A **run** is one agent, one app build and the tests named when asking, in one unbroken use of the Shield. It ends when those tests finish or stop, or the agent stops using the Shield. Another build, test, retry or setting change needs your word again. One agent uses the Shield at a time.
- Install only with `app-tv/scripts/install.sh <serial> <apk>`, which takes a signed, non-debuggable APK for a physical TV. While the Shield is attached, never run Gradle's `installDebug` or any `connected*AndroidTest`: they install on every attached device.
- Open the lab once, then copy only the files the run needs into its folder: `adb -s <serial> push <file> /sdcard/Android/data/cloud.jellyscale.octave.dogfood.lab/files/test-media/`. That adb may write there, and that the lab reads it, is unverified; if not, stop and agree another way.
- When the run ends, also after a failure or a stop, remove them: `adb -s <serial> shell rm -r /sdcard/Android/data/cloud.jellyscale.octave.dogfood.lab/files/test-media`. Then confirm with `adb -s <serial> shell ls /sdcard/Android/data/cloud.jellyscale.octave.dogfood.lab/files` that the folder is gone. If it cannot be removed, tell you.

Write down once: Shield model and software version, TV, receiver, how they are cabled, and the Shield's picture, surround and frame-rate settings. For tests 2 to 6 include its dynamic-range and content-matching settings: an output fixed to HDR or Dolby Vision keeps SDR in HDR, and one fixed to SDR hides HDR (exact setting names and behaviour unverified). Change a setting only with your agreement, and put it back.

## What counts

A test **passes** only when you and the app agree, and adb does not contradict them:

1. **You:** what the TV and receiver show and sound like. Their info panels are the final word on what reaches them.
2. **App:** what the player reports. Anything not reported reads "Unknown"; HDR is named only when the display reports it. Picture size comes from the player's decoder or video format. The TV's readout gives only the output mode: the Shield can upscale, so "4K" there does not prove 4K playback.
3. **adb:** read while the file plays. It counts only for the facts under "adb checks", and only where its output actually reports the fact. Where it is silent, record "not reported": that neither passes nor fails. Where it contradicts you or the app, the test **fails**.

It **fails** on a black screen, wrong colours, missing or wrong sound, or the app claiming more than the TV or receiver shows. It is **not proven** if the file or equipment is missing. If your TV or receiver cannot do a format, it passes only with a correct fallback that the app names truthfully; the format stays not proven.

## adb checks

Nobody has run these on this Shield, so which lines carry each fact is unverified. The first run finds them. The output can name other apps and devices: post only the matching lines, with no serial number or address.

| Command (`adb -s <serial> shell …`) | May report (all unverified) | Tests |
|---|---|---|
| `dumpsys display` | Active output mode: size and refresh rate; the HDR types the display offers (not what is playing) | 2 to 6, 11 |
| `dumpsys SurfaceFlinger` | The video's or display's colour space (BT.2020 with PQ or HLG); not expected to prove Dolby Vision | 2 to 6 |
| `dumpsys media.audio_flinger` | The active output: a compressed format (AC3, E-AC3, DTS, DTS-HD, TrueHD) or PCM, and its channel count; not Atmos | 7 to 10, 13 |

adb is no evidence for tests 1 and 12, or for the decoder, profile or picture size in any test.

In the app, read the video decoder, the video format, picture size and Dolby Vision profile, and the audio output format (passthrough or decoded). The decoder and audio output come from the player's own events, not from the file's labels.

## What today's player allows

The lab shows, in one screen: phase, failure, position, speed played and asked, whether speed can change and whether other speeds decode passed-through sound, a track or speed switch in progress or failed; the video format, decoder (and whether hardware), decoded size, pixel shape, aspect ratio, Dolby Vision profile, range shown, frame rate, display rate and frame-rate match; the audio format, channels, Atmos, passed through or decoded, audio decoder and the sound tracks. Anything not reported reads "Unknown". Up hides the facts, so the picture's edges can be seen; Down switches between 1x and 1.5x; Menu plays the next sound track. The generated SDR files are marked BT.709, so the range reads SDR.

| Tests | With today's player |
|---|---|
| 1 | Can run in full: decoder, format and SDR are reported. Whether the Shield has a hardware AV1 decoder is unverified |
| 2 | Can run in full: HDR10 is named only when the display reports it, and the size is the decoder's. The app does not name the colour primaries; adb does. Whether the Shield decodes this 4K file in Octave is unverified (the emulator's software decoder failed it) |
| 3 | Can run. Without Dolby Vision on the TV the player is built to refuse profile 5 ("Failure: DECODER_UNAVAILABLE"), the clear refusal the test asks for; unproven on a device |
| 4, 5 | Can run. Without Dolby Vision the base layer plays and the range names it (8.1 as HDR10, 8.4 as HLG). That Media3 reads the profile from Dolby's sample files is unverified |
| 6 | Can run on a TV with Dolby Vision. On one without, the player refuses profile 7 instead of playing its HDR10 layer, so that branch cannot pass until the player moves to a Media3 release with that fallback |
| 7, 8 | Can run in full: format, channels, and passed through or decoded. For the speed check, press Down for 1.5x then again for 1x: "Speed" shows the speed played and asked, "Other speeds decode the sound" says passthrough is in use, and "Switch" shows the sound being reopened. That passthrough returns at 1x is unproven on a device |
| 9 | Can run. That Media3 names DTS-HD Master Audio as DTS-HD rather than its DTS core is unverified |
| 10 | Can run. Dolby Digital Plus with Atmos in MP4 reads "Atmos: yes"; in MKV, and TrueHD, it reads "Unknown", so there the receiver alone decides. Menu picks the TrueHD track if your film starts with another |
| 11 | Can run with the MP4 files: frame rate, display rate and match are reported. Whether the Shield switches when the player asks is unverified (see above). MKV files report no frame rate, so a film in MKV is not matched |
| 12 | Can run in full: decoded size and pixel shape are reported, and Up hides the facts |
| 13 | As tests 7 and 8, reading "Sound output: decoded". The player has no setting of its own to turn passthrough off |

## Tests

Generated files come from `android/app-tv/scripts/generate-samples.sh`. In the surround files one speaker sounds at a time, 3 s each: front left, front right, centre, subwoofer, surround left, surround right.

| # | Plays | You must see or hear | App and adb | Pass |
|---|---|---|---|---|
| 1 | `h264-1080p-23.976.mp4`, `hevc-1080p-sdr.mkv`, `av1-1080p-10bit.mkv` | Smooth moving pattern, steady tone | Decoder name; SDR | H.264 and HEVC play. AV1 plays smoothly, or says it cannot (a hardware AV1 decoder on the Shield is unverified) |
| 2 | `hevc-2160p-hdr10.mkv`, then H.264 | TV shows HDR, then returns to SDR if the Shield's dynamic-range setting follows the content. A 4K readout is the output mode only. The bars only prove the signal: judge picture quality on a film of yours | HDR10, 3840x2160 from the decoder or video format; BT.2020 PQ | TV and app say HDR10 and the app says 3840x2160; then SDR. With a fixed output setting the switch is not proven |
| 3 | Dolby Vision profile 5 | TV shows Dolby Vision; no purple or green cast | Profile 5; Dolby Vision decoder | Badge and correct colours. Without Dolby Vision on the TV, a clear refusal: never wrong colours |
| 4 | Dolby Vision profile 8.1 | Dolby Vision, or HDR10 if your TV lacks it | Profile 8; the range actually shown | You and the app name the same range, and adb does not contradict it |
| 5 | Dolby Vision profile 8.4 | Dolby Vision, or HLG | As test 4 | As test 4 |
| 6 | **Your** profile 7 film | Dolby Vision, or its HDR10 layer; correct colours | As test 4 | As test 4. Whether the Shield plays profile 7 is unverified |
| 7 | `ac3-5.1.mkv` | Receiver shows Dolby Digital 5.1; each speaker in order | AC-3 passthrough; AC-3 output | Format and all six positions right |
| 8 | `dts-core-5.1.mkv` | Receiver shows DTS 5.1; each speaker in order | DTS passthrough; DTS output | As test 7 |
| 9 | DTS-HD MA 5.1, then 7.1 | Receiver shows DTS-HD Master Audio, not plain DTS, with an input layout of 5.1, then 7.1 | DTS-HD passthrough; each file's channel count | For each file the receiver names Master Audio **and** its matching layout. A layout the receiver cannot show or play is not proven |
| 10 | Dolby Digital Plus with Atmos; then **your** TrueHD Atmos film | Receiver shows Atmos with the right carrier (Dolby Digital Plus or TrueHD) | E-AC-3 JOC, then TrueHD passthrough. Atmos reads "Unknown" if the player cannot tell | The receiver shows Atmos for each |
| 11 | The six `h264-1080p-<rate>.mp4` files: 23.976, 24, 25, 29.97, 50, 59.94 | TV's panel shows a matching rate (see below; it may round); the pattern moves without a regular hitch; the old rate returns on leaving | Frame rate; `dumpsys display`, if it reports enough decimals | Each rate the display offers is matched and restored; a missing one is recorded. With matching off in settings, nothing switches |
| 12 | `shape-wide-1920x804.mkv`, `shape-anamorphic-1440x1080.mkv` | The white square is square, and the white border at the picture's edge shows on all four sides. The wide file has bars above and below; the other fills the screen | Size and pixel shape | Square, with the whole border visible. A missing side means cropping, by the app or the TV's overscan: find which before passing |
| 13 | Tests 7 and 8 with passthrough off or unsupported (agreed setting change) | Receiver shows PCM. All six tones are heard, each from its own speaker, or from the downmix position written down before playing | PCM output. That the player or Shield can decode DTS to PCM is unverified | All six tones heard where expected, for each file, and the app does not claim passthrough. A missing tone, the subwoofer's too, fails |

A **matching** refresh rate equals the file's frame rate, or a whole multiple of it, within 0.01 Hz: 23.976 matches 23.976 or 47.952 Hz, not 24; 25 matches 25 or 50 Hz. Rates are the exact ones (23.976 is 24000/1001, 29.97 is 30000/1001, 59.94 is 60000/1001). If neither the TV nor adb shows enough decimals to tell a pair such as 23.976 and 24 apart, that match is not proven.

`subtitles.mkv` (SRT, ASS, VobSub) and `subtitles.en.srt` are for stage D, not these tests.

## Files we do not generate

Download at test time, outside the code, for testing only. Never commit or share them. Nothing has been downloaded yet. Links checked 2026-11-28.

| Tests | Source | Licence | Checked |
|---|---|---|---|
| 3 to 5 | [Dolby Laboratories' test contents](https://github.com/DolbyLaboratories/dolby-vision-contents): profiles 5, 8.1, 8.4, in 1080p and 4K | None stated in its README, and GitHub finds no licence file. A `.docx` beside the videos is unread | Listing and README load. The videos are Git LFS pointers; one 1080p file's media link answers (about 142 MB). The others were not requested |
| 9 | FFmpeg test suite: [7.1](https://fate-suite.ffmpeg.org/dts/) (`master_audio_7.1_24bit.dts`), [5.1 and 7.1](https://fate-suite.ffmpeg.org/dts/dcadec-suite/) (`xll_51_24_48_768.dtshd`, `xll_71_24_48_768_0.dtshd`) | Unverified. A contributor [wrote in 2019](https://ffmpeg.org/pipermail/ffmpeg-user/2019-February/043455.html) that many of the suite's files are non-free | Both listings load and name the files. The streams are very short: whether the receiver can be read, even with one looped into a longer file, is unverified. Otherwise use a film of yours |
| 10 | [Dolby's test signals](https://professionalsupport.dolby.com/s/article/Endpoint-Device-Testing-for-Streaming-Services?language=en_US) | Testing only, as 018 records; terms unverified | **Did not load** from the development machine (certificate not verified). Download unverified. Dolby's [Digital Plus kit page](https://ott.dolby.com/OnDelKits/DDP/Dolby_Digital_Plus_Online_Delivery_Kit_v1.5/help_files/topics/kit_wrapper_MP4_multiplexed_streams.html) loads and lists Atmos MP4 files, © Dolby with no licence on that page; the one file requested answered 403 |
| 6, 10 | **Your own** Dolby Vision profile 7 and TrueHD Atmos films | Yours; they stay with you | No other source: without them both stay not proven |

## Results

For each run, add to octave#407: date, app commit, test number, what you saw and heard, the app's report, the matching adb lines, and pass, fail or not proven. The board is public: leave out the titles and file names of your own films, in the adb lines too. A format that fails goes to a server conversion with its reason, never a black screen.
