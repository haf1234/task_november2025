plugins {
	id("com.android.application")
	id("org.jetbrains.kotlin.android")
	id("com.google.dagger.hilt.android")
	kotlin("kapt")
}

android {
	namespace = "com.o2.scratchcard"
	compileSdk = 35

	defaultConfig {
		applicationId = "com.o2.scratchcard"
		minSdk = 24
		targetSdk = 35
		versionCode = 1
		versionName = "1.0"
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
		vectorDrawables { useSupportLibrary = true }
	}

	buildTypes {
		release {
			isMinifyEnabled = false
			proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
		}
		debug { isMinifyEnabled = false }
	}

	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_17
		targetCompatibility = JavaVersion.VERSION_17
	}
	kotlinOptions { jvmTarget = "17" }

	buildFeatures {
		compose = true
		buildConfig = true
	}
	composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }

	packaging {
		resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" }
	}

	flavorDimensions += "env"
	productFlavors {
		create("production") {
			dimension = "env"
			buildConfigField("String", "BASE_URL", "\"https://api.o2.sk/\"")
		}
	}
}

kapt {
	correctErrorTypes = true
}

dependencies {
	implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.24")

	// AndroidX base
	implementation("androidx.core:core-ktx:1.13.1")
	implementation("androidx.appcompat:appcompat:1.7.0")

	// Compose
	implementation(platform("androidx.compose:compose-bom:2024.10.01"))
	implementation("androidx.activity:activity-compose:1.9.3")
	implementation("androidx.compose.ui:ui")
	implementation("androidx.compose.ui:ui-tooling-preview")
	implementation("androidx.compose.material3:material3:1.3.0")
	implementation("androidx.compose.material:material-icons-extended")
	debugImplementation("androidx.compose.ui:ui-tooling")

	// Navigation Compose
	implementation("androidx.navigation:navigation-compose:2.8.3")

	// Material Components (for XML theme)
	implementation("com.google.android.material:material:1.12.0")

	// Lifecycle + ViewModel
	implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
	implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.6")
	implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.6")

	// Hilt
	implementation("com.google.dagger:hilt-android:2.52")
	kapt("com.google.dagger:hilt-compiler:2.52")
	implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

	// Coroutines
	implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
	testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")

	// Retrofit + Moshi
	implementation("com.squareup.retrofit2:retrofit:2.11.0")
	implementation("com.squareup.retrofit2:converter-moshi:2.11.0")
	implementation("com.squareup.moshi:moshi-kotlin:1.15.1")

	// Testing
	testImplementation("junit:junit:4.13.2")
}


