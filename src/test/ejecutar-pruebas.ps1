# Ejecutar desde PowerShell con JAVA_HOME apuntando al JDK 17.
# Los historiales de prueba nunca se escriben en la raíz del proyecto.
$ErrorActionPreference = 'Stop'
$raizProyecto = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
if (-not $env:JAVA_HOME) {
    throw 'Define JAVA_HOME con la carpeta de tu JDK 17 antes de ejecutar las pruebas.'
}
$javaPruebas = Join-Path $env:JAVA_HOME 'bin\java.exe'
$palabrasOriginales = Join-Path $raizProyecto 'palabras.txt'
$historialOriginal = Join-Path $raizProyecto 'historial.txt'
$huellaPalabras = (Get-FileHash -LiteralPath $palabrasOriginales -Algorithm SHA256).Hash
$existiaHistorial = Test-Path -LiteralPath $historialOriginal
$huellaHistorial = $null
if ($existiaHistorial) {
    $huellaHistorial = (Get-FileHash -LiteralPath $historialOriginal -Algorithm SHA256).Hash
}

Push-Location -LiteralPath $raizProyecto
try {
    & '.\mvnw.cmd' -o -DskipTests test-compile
    if ($LASTEXITCODE -ne 0) { throw 'Falló la compilación Maven.' }

    $clases = Join-Path $raizProyecto 'target\classes'
    $clasesPruebas = Join-Path $raizProyecto 'target\test-classes'
    $classpathPruebas = "$clases;$clasesPruebas"
    & $javaPruebas '-Dfile.encoding=UTF-8' -cp $classpathPruebas com.univalle.hangmangame.model.PruebaHangmanModel
    if ($LASTEXITCODE -ne 0) { throw 'Fallaron las pruebas del Modelo.' }
    & $javaPruebas '-Dfile.encoding=UTF-8' -cp $classpathPruebas com.univalle.hangmangame.persistencia.PruebaManejoDatos
    if ($LASTEXITCODE -ne 0) { throw 'Fallaron las pruebas de persistencia.' }

    [xml]$pomPruebas = Get-Content -LiteralPath 'pom.xml'
    $dependenciaJavafx = $pomPruebas.project.dependencies.dependency |
        Where-Object { $_.artifactId -eq 'javafx-controls' }
    $versionJavafx = $dependenciaJavafx.version
    $repositorioMaven = Join-Path $env:USERPROFILE '.m2\repository\org\openjfx'
    $rutasModulos = @($clases)
    foreach ($modulo in @('javafx-base', 'javafx-graphics', 'javafx-controls', 'javafx-fxml')) {
        $archivoModulo = Join-Path $repositorioMaven "$modulo\$versionJavafx\$modulo-$versionJavafx-win.jar"
        if (-not (Test-Path -LiteralPath $archivoModulo)) {
            throw "No se encontró $archivoModulo. Ejecuta Maven para descargar las dependencias del proyecto."
        }
        $rutasModulos += $archivoModulo
    }

    $directorioPruebas = Join-Path $raizProyecto ('target\hangman-integracion-' + [guid]::NewGuid().ToString('N'))
    New-Item -ItemType Directory -Path $directorioPruebas | Out-Null
    Set-Content -LiteralPath (Join-Path $directorioPruebas '.solo-pruebas-hangman') -Value 'Solo datos de prueba.'
    Write-Output "Directorio aislado de integración: $directorioPruebas"
    Push-Location -LiteralPath $directorioPruebas
    try {
        & $javaPruebas '-Dfile.encoding=UTF-8' "-Dhangman.palabrasOriginales=$palabrasOriginales" `
            --module-path ($rutasModulos -join ';') `
            --patch-module "com.univalle.hangmangame=$clasesPruebas" `
            -m com.univalle.hangmangame/com.univalle.hangmangame.controller.PruebaHangmanIntegracion `
            2> 'errores-de-archivo-y-diagnostico.log'
        if ($LASTEXITCODE -ne 0) {
            throw "Fallaron las pruebas de integración. Revisa $directorioPruebas\errores-de-archivo-y-diagnostico.log"
        }
    } finally {
        Pop-Location
    }
} finally {
    Pop-Location
    if ((Get-FileHash -LiteralPath $palabrasOriginales -Algorithm SHA256).Hash -ne $huellaPalabras) {
        throw 'Las palabras originales cambiaron durante las pruebas.'
    }
    if ((Test-Path -LiteralPath $historialOriginal) -ne $existiaHistorial) {
        throw 'Cambió la existencia del historial original durante las pruebas.'
    }
    if ($existiaHistorial -and (Get-FileHash -LiteralPath $historialOriginal -Algorithm SHA256).Hash -ne $huellaHistorial) {
        throw 'El historial original cambió durante las pruebas.'
    }
    Write-Output 'Verificado: palabras.txt e historial.txt originales permanecen intactos.'
}
