# Kluczowe dla Retrofit: zachowuje informacje o typach danych (naprawia ClassCastException)
-keepattributes Signature, InnerClasses, EnclosingMethod, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Zachowaj bibliotekę Retrofit
-keep class retrofit2.** { *; }
-keepattributes *Annotation*
-dontwarn retrofit2.**

# Zachowaj bibliotekę Gson
-keep class com.google.gson.** { *; }
-keep class sun.misc.Unsafe { *; }

# Zachowaj wszystkie Twoje klasy w projekcie, aby R8 ich nie zmieniało
-keep class com.rafalgutkowski.rescuetheball.** { *; }

# Zachowaj numery linii, żeby logcat pokazywał sensowne błędy
-keepattributes SourceFile,LineNumberTable