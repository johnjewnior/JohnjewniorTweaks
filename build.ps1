$ErrorActionPreference = 'Stop'
$instance = 'C:\Users\matteo\AppData\Roaming\PrismLauncher\instances\1.21.11(2)\minecraft'
$libraries = 'C:\Users\matteo\AppData\Roaming\PrismLauncher\libraries'
$cp = @(
    (Resolve-Path 'mixinextras-0.5.5.jar').Path,
    (Resolve-Path 'orbit-0.2.4.jar').Path,
    (Resolve-Path 'starscript.jar').Path,
    "$instance\.fabric\remappedJars\minecraft-1.21.11-0.20.1\client-intermediary.jar",
    'C:\Users\matteo\.t3\userdata\attachments\796aaa24-6275-4897-92b2-7dc51b83feb5-2d634116-91cc-4b86-8321-fd4e41bf15e7-jar.jar',
    "$instance\mods\meteor-client-1.21.11-86(1).jar",
    "$instance\mods\hunterbuddy-1.0.7.jar.disabled",
    "$instance\mods\xaeroworldmap-fabric-1.21.11-1.47.2.jar",
    "$instance\mods\baritone-api.jar",
    "$libraries\com\google\guava\guava\33.6.0-jre\guava-33.6.0-jre.jar",
    "$libraries\net\fabricmc\fabric-loader\0.20.1\fabric-loader-0.20.1.jar",
    "$libraries\net\fabricmc\sponge-mixin\0.17.5+mixin.0.8.7\sponge-mixin-0.17.5+mixin.0.8.7.jar",
    "$libraries\com\google\code\gson\gson\2.14.0\gson-2.14.0.jar",
    "$libraries\org\joml\joml\1.10.9\joml-1.10.9.jar",
    "$libraries\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar",
    "$libraries\it\unimi\dsi\fastutil\8.5.18\fastutil-8.5.18.jar",
    "$libraries\com\mojang\authlib\10.0.77\authlib-10.0.77.jar",
    "$libraries\com\mojang\brigadier\1.3.11\brigadier-1.3.11.jar",
    "$libraries\com\mojang\datafixerupper\10.0.21\datafixerupper-10.0.21.jar"
)
$sources = Get-ChildItem -LiteralPath 'src' -Recurse -File -Filter '*.java' | ForEach-Object FullName
if (Test-Path 'build\classes') {
    Remove-Item -LiteralPath 'build\classes' -Recurse -Force
}
New-Item -ItemType Directory -Force -Path 'build\classes' | Out-Null
javac --release 21 -proc:none -encoding UTF-8 -cp ($cp -join ';') -d build\classes $sources
if ($LASTEXITCODE -ne 0) { throw "javac failed with exit code $LASTEXITCODE" }
