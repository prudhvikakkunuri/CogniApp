# Add project specific ProGuard / R8 rules here.
# AndroidX, Jetpack Compose, and Lifecycle ship consumer keep rules automatically.

# Preserve source file names and line numbers for readable Play Console crash traces.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep ViewModel subclass constructors used by AndroidX viewModels() factory reflection.
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    public <init>();
}

# Keep Android SpeechRecognizer and TextToSpeech callbacks intact.
-keep class android.speech.RecognitionListener { *; }
-keep class android.speech.tts.UtteranceProgressListener { *; }
