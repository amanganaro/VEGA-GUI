# Changelog

Beta builds (`-b1`, `-b2`, ...) are handed to testers and listed under the version they lead to; the version gets
its date when the official build is distributed.

## 1.2.9 - not released yet

### 1.2.9-b8 - 06/12/2026
- Core 1.4.1 and VegaModels-All 1.4.1. Predictions do not change.
- The Daphnia DEMETRA model shows version 1.0.6 in the reports (was 1.0.5): only the number changes. The module of
  the Steroidogenesis (ED screen) model now has the version its reports already showed, 2.0.0.
- **Settings file `vega.cfg`** in the VEGA folder (`~/vega-gui`), created at the first start with the defaults and a
  comment for each key. Command-line options and `-D` properties override it.
  - `python.models` = `ask` / `yes` / `no`. The answer to the question about downloading conda is now remembered, so
    it is no longer asked at every start while conda is missing. `no` turns the Python models off even when an
    environment is available.
  - `log.level` = `OFF` ... `TRACE` (default `INFO`) sets the level of the VEGA messages in `logs/vega.log`; it can
    also be given with `-Dvega.log.level`. The libraries stay at `INFO`. A misspelt level falls back to `INFO` with a
    warning in the log, instead of being silently misread by log4j.
  - `models.select.all` = `true` selects every model at start-up, as the `-all` option does.
- **The extracted model files are refreshed when the version changes.** At start-up VEGA records its version in
  `vega.properties`. When it differs from the recorded one, or nothing is recorded, the folders `models/` and
  `descriptors/` are deleted and extracted again from the new build. The Python environments are kept. This replaces
  the advice of 1.2.9-b7 to delete the `vega-gui` folder by hand. The old `VEGA_global_V3` environment is not removed
  automatically.
- Two VEGA processes sharing the same folder no longer install files at the same time: the second one waits.
- Without the launcher, the logs follow `-Dvega.home` or `VEGA_HOME` instead of always going to `~/vega-gui/logs`.
- **`-uninstall` removes the whole VEGA folder**, logs and `vega.cfg` included, waiting first for any other VEGA that
  is installing. The logs used to be left behind. Files not put there by VEGA are kept, and so is the folder holding
  them. The final message now comes after the files are actually removed, and says so if something could not be
  removed.
- **Start-up errors.** A failure of the Python models (files not extracted, environment not available) is now a
  warning: VEGA starts without them, as it already did by accident, since the main window was closed and then shown
  again. Some of these failures used to reach the generic error handler, wrapped in a generic exception; now
  everything in the Python phase is handled the same way. A failure to build the model list is fatal: VEGA shows the
  error and closes. Before, it could leave the loading window open, which has no close button, and the main window
  never appeared.
- **Loading window.** It is taller and shows messages on two lines, so long ones are no longer cut. New messages:
  "Loading the models" while the model list is built, "Extracting the files of model ..." for each Python model
  whose files are extracted, and "Waiting for another VEGA ..." when another VEGA is installing in the same folder.

### 1.2.9-b7 - 05/12/2026
- The Python environment is now `VEGA_global_V4` and no longer contains TensorFlow, which no model and no descriptor
  has used since the CDDD encoder moved to NumPy: it was 1.3 GB of the 2.3 GB environment. **The win-x64 build is
  about 1.3 GB smaller.** Predictions do not change: the environment installs the same package versions as before.
- The environment is renamed, not rebuilt under the old name, because an environment already present in the VEGA
  folder is never replaced. **An installation that has already run Python models must be removed first**: delete the
  `vega-gui` folder in your home directory, otherwise the models keep the files of the previous environment and fail
  to start.
- With VegaPythonEnv-Global 1.1.0 and the republished Core 1.4.0, VegaModels-All 1.4.0 and VegaResources-Cddd 1.2.0.

### 1.2.9-b6 - 05/12/2026
- VegaModels-All 1.4.0, with Core 1.4.0 and VegaResources-Cddd 1.2.0: the CDDD descriptors are computed by an
  encoder written in NumPy instead of TensorFlow. The trained model is a sixth of the size (100 MB instead of
  635 MB), and the descriptors run in the same Python environment as the models: the dedicated CDDD environment
  (Python 3.6, TensorFlow 1.10) is no longer installed, and the win-x64 build is about 500 MB smaller.
- Reproducibility of the CDDD descriptors: 1.2.9-b1 made them stable by adding filler molecules up to a multiple of
  128; the encoder now always works on blocks of 16 rows, completed with empty rows, so the descriptors of a molecule
  never depend on the molecules computed with it. The guarantee holds within one installation: two different
  machines can still differ in the last digits, because the result depends on the installed math library.
- **Predictions can change** for the models based on CDDD descriptors (DILI (Bayer/ONTOX), Apical Cardiotoxicity,
  Mitochondrial Dysfunction, Cardiotoxicity Multitask, ONTOX assays): the descriptors differ from the TensorFlow ones
  by at most 3.2e-06. On the training sets and on the reference dataset of these 29 models, four molecules change
  class, all of them within 0.02 of the 0.5 threshold: three for the ACE assay and one for the BMP assay (ONTOX).
- The Python environment is now prepared by the Core in one way for every model: an environment already in the VEGA
  folder is used, otherwise the one shipped by the win-x64 build is extracted, otherwise it is created with conda.
  Conda is downloaded, after asking, only when none of these is available. The generic build can now run the Python
  models on Windows too, through conda.
- The uninstallation no longer extracts the model files only to delete them: it removes conda, if VEGA installed it,
  and then the whole VEGA folder.
- Model versions: the version shown for each model in the reports now matches the version of its module.
- Developmental Toxicity (CAESAR) 2.2.0, already in VegaModels-All 1.3.4: the model reads its trained forest
  instead of training it again with WEKA at every start, with identical predictions; WEKA is no longer part of VEGA
  and is removed from the list of libraries.

### 1.2.9-b5 - 22/11/2026
- About box: the website link points to www.vegahub.eu instead of the old www.vega-qsar.eu
- This changelog now describes the three changes of 1.2.9-b1 that can alter a prediction, and which models they
  affect

### 1.2.9-b4 - 22/11/2026
- About box: ProtoQSAR logo next to the Mario Negri one, linking to the ProtoQSAR Italia website; new line with a
  link to the source code on GitHub; the list of open source libraries is removed and the window is shorter

### 1.2.9-b3 - 22/11/2026
- Two explicit build variants: `generic` (default, no Python environment inside) and `win-x64`
  (`mvn -P win-x64 package`, ships the conda-pack environments for Windows x86_64). The profile `with-condapack` is
  replaced by `win-x64`. The jar name carries the variant (`Vega-GUI-<version>-generic.jar`,
  `Vega-GUI-<version>-win-x64.jar`), and so do the log at start-up and the About box.
- VegaModels-All 1.3.3: the Python models no longer bring the Python environment, so the generic build is about
  1.2 GB instead of about 3 GB (most of what is left is model data: the CDDD encoder and the DiliBayer model files). Python models in the generic build still need the environment resolver planned
  for the Core: until then, ship the win-x64 build.

### 1.2.9-b2 - 22/11/2026
- All local files (logs, conda, Python environments, model scripts, CDDD files, PaDEL service) live under a single
  folder, `~/vega-gui`, which can be moved with `-Dvega.home=<path>` or the `VEGA_HOME` environment variable. It is
  separate from the folders of the previous releases, so this build installs everything again the first time and can
  coexist with an older VEGA on the same machine. Uninstallation (`-uninstall`) removes this folder.
- VegaModels-All 1.3.2, with Core 1.3.25 and the CDDD models on VegaResources-Cddd 1.1.1: the trained CDDD model
  stays in the VEGA folder instead of the location of the cddd library, and the Mitochondrial Dysfunction model
  files, which could not be extracted on a fresh installation, are fixed

### 1.2.9-b1 - 21/11/2026
- Updated to VegaModels-All 1.3.1, which brings Core 1.3.24:
    - PaDEL descriptors are computed by a separate local service, started on demand by the models that need it
    - the CDDD model files come from VegaResources-Cddd, with the corrected `app-cddd.py`
- **Predictions can change** in this build, for three independent reasons, each described below: the BCF Meylan
  model no longer alters the molecule it is given, the Cramer and Verhaar schemes are computed by VEGA itself, and
  the CDDD descriptors are now reproducible

#### Predictions that can change: BCF Meylan altered the molecule

When a model looks for a structural fragment, the chemistry library it uses re-reads the molecule first and rewrites
how its rings and aromatic bonds are described. BCF Meylan let it do so on the molecule itself, and all the models
of a run share one molecule: every model executed after BCF Meylan therefore saw a structure described differently
from the one VEGA had prepared, and could return a different result. Run one at a time, those models gave the
correct value; run together, as the application does, they did not.

BCF Meylan (and its copies in BCF Arnot-Gobas) now searches for its fragments without letting the molecule be
rewritten, which is what every other model in VEGA already did.

Affected molecules are those with heteroaromatic or sulphur-containing rings; everything else is unchanged. On a
test of 50 molecules, 99.6% of the values are identical to the previous version, and the models that changed now
return the values they return when run in isolation. The models that can be affected are the LogP models and
everything that is computed from them:

- LogP (Meylan-Kowwin), LogP (ALogP), LogP (MLogP)
- BCF (Arnot-Gobas), kM/Half-Life (Arnot-EpiSuite)
- Algae EC50 and NOEC (IRFMN), Daphnia Magna EC50 and NOEC (IRFMN), LC50 (DEMETRA) and LC50 (EPA)
- Fish LC50 (IRFMN), LC50 (NIC), NOEC (IRFMN), Fathead Minnow LC50 (EPA), MOA fish toxicity (EPA T.E.S.T.)
- Water solubility (IRFMN), Vapour Pressure and Melting Point (CONCERT/Kode), Melting Point (CONCERT/KNN)
- Persistence in soil and in water, quantitative models (IRFMN)
- Skin permeation (Potts and Guy) and (Ten Berge), Plasma Protein Binding LogK (IRFMN)
- Aromatase activity (IRFMN) and (TOX21), P-Glycoprotein activity (NIC), Hepatic Steatosis MIE assays for NRF2,
  PPARg up and PXR up (TOXCAST)

A molecule found in a model's training set can now be recognised again, so a few predictions are replaced by the
experimental value of that molecule.

#### Predictions that can change: Cramer and Verhaar

The Cramer and Verhaar classifications were computed through the external ToxTree library, which was built for a
chemistry toolkit much older than the one VEGA uses. The decision rules of both schemes have been rewritten inside
VEGA, so that they now read the molecule exactly as the rest of the application does. The rules themselves are
unchanged, including the known quirks of the original, which were kept on purpose so that results stay comparable.

Both schemes were checked question by question against the original on thousands of molecules. The classification
is the same for 99.9% of them. What changes are molecules the old library could not read at all, which were
reported as not classified and now get their class, plus a few whose class moves by one step. In the test of 50
molecules, one carotenoid moved from Cramer class II (Intermediate) to class I (Low).

#### Predictions that can change: the models based on CDDD descriptors

The CDDD descriptors, used by the DILI (Bayer/ONTOX), Apical Cardiotoxicity, Mitochondrial Dysfunction,
Cardiotoxicity Multitask and ONTOX assay models, were not exactly reproducible: the same molecule could get
slightly different descriptors depending on how many molecules were computed with it, and the difference could
reach the predicted probabilities. The descriptor calculation is now stable, and always returns the same values for
the same molecule.

The predicted class does not change: in the test of 50 molecules the differences are in the second or third decimal
of the probability, and every prediction keeps the same Active / Not Active assessment.
- The Core version is fixed by the GUI, and the build fails if a dependency is silently downgraded
- Removed the unused JavaFX dependency
- Compiled for Java 17, the version the Core requires
- The version and build date shown in the window title and in the About box come from the build

## 1.2.8 - date not recorded

## 1.2.7 - date not recorded
- Fixed problem in CDDD script when there is only one invalid molecule (also valid for previous version with a clean installation)
- Use of python environment in Windows OS instead of conda environment, built with conda-pack
- For Windows OS put the packed environment inside the resource of the jar
- Changed the miniconda server where download in linux and macos to miniforge repo instead of anaconda repo.
- Fixed tag of ISS-CARC-GX model

## 1.2.6 - 29/01/2026
- Fixed the bug for paths containing spaces for conda
- Added more verbosity to the possible problems in model setup
- The conda environments now use only public free without license channels, no more conda default channel in conda env
- Enhanced the logs
- Added the possibility to run VEGA without installing conda
- New models released:
    - DIO1 (ED SCREEN)
    - TTR (ED SCREEN)
- Updated models released:
    - STEROIDOGENESIS (ED SCREEN)

## 1.2.5 - 21/10/2025
- Included a custom conda installation to run python models
- Introduced logs to monitor the problems
- CDDD from Bayer descriptors calculator added
- New models released:
    - DILI (BAYER)
    - APICAL CARDIO TOX (ALTERNATIVE)
    - MITOCHONDRIAL DYSFUNCTION (ALTERNATIVE)
    - CARDIO TOX MULTITASK (ALTERNATIVE)
    - ACE (ONTOX)
    - NMDA (ONTOX)
    - PXR (ONTOX)
    - ACHE (ONTOX)
    - AHR (ONTOX)
    - AT1R (ONTOX)
    - BMP (ONTOX)
    - BSEP (ONTOX)
    - COX1 (ONTOX)
    - CYP26 (ONTOX)
    - FGFR1 (ONTOX)
    - FGFR2 (ONTOX)
    - FGFR3 (ONTOX)
    - FGFR4 (ONTOX)
    - GR (ONTOX)
    - HDEAC (ONTOX)
    - OAT1 (ONTOX)
    - PPARA (ONTOX)
    - PPARD (ONTOX)
    - PPARG (ONTOX)
    - THRA (ONTOX)
    - THRB (ONTOX)
    - TTR (ONTOX)
    - VGSC (ONTOX)
    - WNT (ONTOX)
    - STEROIDOGENESIS (OBERON)
