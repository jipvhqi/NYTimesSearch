# New York Times Article Search

**New York Times Article Search** is an android app that allows a user to search for articles on web using simple filters. The app utilizes [New York Times Search API](http://developer.nytimes.com/docs/read/article_search_api_v2).

Time spent: **40** hours spent in total

> **Note:** The API key this project was built with has expired, and The New York Times no longer accepts registration for its APIs, so the app can't currently be run on a device. You can still watch the [Video Walkthrough](https://imgur.com/AzMKZG4) to see its features.

## User Stories

The following **required** functionality is completed:

*  User can enter a search query that will display a grid of news articles using the thumbnail and headline from the New York Times Search API.
*  User can click on "settings" which allows selection of **advanced search options** to filter results.
*  User can configure advanced search filters such as:
  *  Begin Date (using a date picker)
  *  News desk values (Arts, Fashion & Style, Sports)
  *  Sort order (oldest or newest)
*  Subsequent searches have any filters applied to the search results.
*  User can tap on any article in results to view the contents in an embedded browser.
*  User can **scroll down to see more articles**. The maximum number of articles is limited by the API search.
*  Implements robust error handling, [check if internet is available](http://guides.codepath.com/android/Sending-and-Managing-Network-Requests#checking-for-network-connectivity), handle error cases, network failures.
*  Used the **ActionBar SearchView** or custom layout as the query box instead of an EditText.
*  Replaced Filter Settings Activity with a lightweight modal overlay.
*  Improve the user interface and experiment with image assets and/or styling and coloring.
*  Use the [RecyclerView](http://guides.codepath.com/android/Using-the-RecyclerView) with the `StaggeredGridLayoutManager` to display improve the grid of image results.
*  For different news articles that only have text or only have images, use [Heterogenous Layouts](http://guides.codepath.com/android/Heterogenous-Layouts-inside-RecyclerView) with RecyclerView.
*  Use Parcelable instead of Serializable using the popular [Parceler library](http://guides.codepath.com/android/Using-Parceler).
*  Replace all icon drawables and other static image assets with [vector drawables](http://guides.codepath.com/android/Drawables#vector-drawables) where appropriate.
*  Replace Picasso with [Glide](http://inthecheesefactory.com/blog/get-to-know-glide-recommended-by-google/en) for more efficient image rendering.
*  Leverages the popular [GSON library](http://guides.codepath.com/android/Using-Android-Async-Http-Client#decoding-with-gson-library) to streamline the parsing of JSON data.
*  Leverages the [Retrofit networking library](http://guides.codepath.com/android/Consuming-APIs-with-Retrofit) to access the New York Times API.
*  Replace the embedded `WebView` with [Chrome Custom Tabs](http://guides.codepath.com/android/Chrome-Custom-Tabs) using a custom action button for sharing.

## Video Walkthrough

Here's a walkthrough of implemented user stories:

[Link to GIF Walkthrough](https://i.imgur.com/AzMKZG4.gif)

## Building

Requirements: the Android SDK with platform 37. Gradle runs on JDK 25 (pinned in `gradle/gradle-daemon-jvm.properties`) and compiles the app with JDK 27; it downloads either JDK if it is not installed.

The project still builds, but loading articles needs a valid New York Times API key with the Article Search API enabled (see the note at the top: new keys are no longer available). If you have one, add it to the untracked `local.properties` file:

    NYT_API_KEY=<your key>

It can also be supplied as the `NYT_API_KEY` environment variable or with `-PNYT_API_KEY=<your key>`. Then:

    ./gradlew assembleDebug        # build
    ./gradlew testDebugUnitTest    # unit tests
    ./gradlew lintDebug            # lint

## Open-source libraries used

- [AndroidX](https://developer.android.com/jetpack/androidx) and [Material Components](https://github.com/material-components/material-components-android) - UI, ViewModel/LiveData, Chrome Custom Tabs
- [Retrofit](https://square.github.io/retrofit/) with [Gson](https://github.com/google/gson) - access to the New York Times API
- [Glide](https://github.com/bumptech/glide) - image loading and caching

## License

    Copyright 2019 Winnie yang

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

        http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.