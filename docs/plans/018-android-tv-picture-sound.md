# 018: picture and sound tests on the Shield

**Platform: Android TV.** Part of stage 0 in [018](018-android-tv.md), repeated through the app at stages C and D. Tracked in octave#407. No test here has been run.

## Before any test

| Needed | State |
|---|---|
| Player library (octave#410) | **Every test needs it.** Playing a file in another app would test the TV and receiver, not Octave |
| A test screen that plays a local file and shows what the player reports | Not built. A real TV takes only a signed, non-debuggable build, and #410 is not known to play local files (unverified): both to settle with the web session. It never ships in a release |
| Frame-rate switching (test 11) | New work in #410. Whether Media3 alone changes the Shield's refresh rate is unverified |
| Signing key, kept outside every copy of the code | Your decision |
| **Your yes for each run** | Asked every time; one yes covers one sitting. One agent uses the Shield at a time |

Write down once: Shield model and software version, TV, receiver, how they are cabled, and the Shield's picture, surround and frame-rate settings. Change a setting only with your agreement, and put it back.

## What counts

A test **passes** only when all three agree:

1. **You:** what the TV and receiver show and sound like. Their info panels are the final word.
2. **App:** what the player reports. Anything not reported reads "Unknown"; HDR is named only when the display reports it.
3. **adb:** what Android reports, read while the film plays.

It **fails** on a black screen, wrong colours, missing or wrong sound, or the app claiming more than the TV or receiver shows. It is **not proven** if the file or equipment is missing. If your TV or receiver cannot do a format, it passes only with a correct fallback that the app names truthfully; the format stays not proven.

## adb checks

Nobody has run these on this Shield, so which lines carry each fact is unverified. The first run finds them. The output can name other apps and devices: post only the matching lines, with no serial number or address.

| Command (`adb -s <serial> shell …`) | Look for |
|---|---|
| `dumpsys display` | Active mode: size and refresh rate; the HDR types the display offers |
| `dumpsys SurfaceFlinger` | The video's or display's colour space (BT.2020 with PQ or HLG) |
| `dumpsys media.audio_flinger` | The active output: a compressed format (AC3, E-AC3, DTS, TrueHD) or PCM, and its channel count |

In the app, read the video decoder, the video format and Dolby Vision profile, and the audio output format (passthrough or decoded). The decoder and audio output come from the player's own events, not from the file's labels.

## Tests

Generated files come from `android/app-tv/scripts/generate-samples.sh`. In the surround files one speaker sounds at a time, 3 s each: front left, front right, centre, subwoofer, surround left, surround right.

| # | Plays | You must see or hear | App and adb | Pass |
|---|---|---|---|---|
| 1 | `h264-1080p-23.976.mp4`, `hevc-1080p-sdr.mkv`, `av1-1080p-10bit.mkv` | Smooth moving pattern, steady tone | Decoder name; SDR | H.264 and HEVC play. AV1 plays smoothly, or says it cannot (a hardware AV1 decoder on the Shield is unverified) |
| 2 | `hevc-2160p-hdr10.mkv`, then H.264 | TV shows HDR and 4K, then returns to SDR. The bars only prove the signal: judge picture quality on a film of yours | HDR10; BT.2020 PQ | TV, app and adb say HDR10, then SDR |
| 3 | Dolby Vision profile 5 | TV shows Dolby Vision; no purple or green cast | Profile 5; Dolby Vision decoder | Badge and correct colours. Without Dolby Vision on the TV, a clear refusal: never wrong colours |
| 4 | Dolby Vision profile 8.1 | Dolby Vision, or HDR10 if your TV lacks it | Profile 8; the range actually shown | All three name the same range |
| 5 | Dolby Vision profile 8.4 | Dolby Vision, or HLG | As test 4 | As test 4 |
| 6 | **Your** profile 7 film | Dolby Vision, or its HDR10 layer; correct colours | As test 4 | As test 4. Whether the Shield plays profile 7 is unverified |
| 7 | `ac3-5.1.mkv` | Receiver shows Dolby Digital 5.1; each speaker in order | AC-3 passthrough; AC-3 output | Format and all six positions right |
| 8 | `dts-core-5.1.mkv` | Receiver shows DTS 5.1; each speaker in order | DTS passthrough; DTS output | As test 7 |
| 9 | DTS-HD MA 5.1 and 7.1 | Receiver shows DTS-HD Master Audio, not plain DTS | DTS-HD passthrough | The receiver names Master Audio |
| 10 | Dolby Digital Plus with Atmos; then **your** TrueHD Atmos film | Receiver shows Atmos with the right carrier (Dolby Digital Plus or TrueHD) | E-AC-3 JOC, then TrueHD passthrough. Atmos reads "Unknown" if the player cannot tell | The receiver shows Atmos for each |
| 11 | The six `h264-1080p-<rate>.mp4` files: 23.976, 24, 25, 29.97, 50, 59.94 | TV's panel shows the matching rate (it may round); the pattern moves without a regular hitch; the old rate returns on leaving | Frame rate; `dumpsys display` tells 23.976 from 24 | Each rate the display offers is matched and restored; a missing one is recorded. With matching off in settings, nothing switches |
| 12 | `shape-wide-1920x804.mkv`, `shape-anamorphic-1440x1080.mkv` | The white square is square. Wide film has bars above and below; the other fills the screen | Size and pixel shape | Nothing stretched or cropped |
| 13 | Tests 7 and 8 with passthrough off or unsupported (agreed setting change) | Sound still plays; receiver shows PCM | PCM output | No silence, and the app does not claim passthrough |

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

For each run, add to octave#407: date, app commit, test number, what you saw and heard, the app's report, the matching adb lines, and pass, fail or not proven. A format that fails goes to a server conversion with its reason, never a black screen.
