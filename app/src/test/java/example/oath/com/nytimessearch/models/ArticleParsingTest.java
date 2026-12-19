package example.oath.com.nytimessearch.models;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;

import org.junit.Test;

import java.util.List;

public class ArticleParsingTest {

    private static List<Article> parse(String docs) {
        return new Gson().fromJson("{\"response\":{\"docs\":" + docs + "}}", SearchResponse.class)
                .articles();
    }

    @Test
    public void parsesArticleFields() {
        Article article = parse("""
                [{
                  "web_url": "https://www.nytimes.com/a.html",
                  "snippet": "A snippet",
                  "headline": {"main": "A headline", "kicker": null},
                  "news_desk": "Sports",
                  "multimedia": []
                }]""").get(0);

        assertEquals("https://www.nytimes.com/a.html", article.getWebUrl());
        assertEquals("A snippet", article.getSnippet());
        assertEquals("A headline", article.getHeadline());
        assertEquals("Sports", article.getNewsDesk());
        assertNull(article.getThumbnailUrl());
    }

    @Test
    public void multimediaArray_usesFirstRenditionOnImageHost() {
        Article article = parse("""
                [{"multimedia": [
                  {"url": "images/2019/03/07/a.jpg", "subtype": "xlarge"},
                  {"url": "images/2019/03/07/b.jpg", "subtype": "thumbnail"}
                ]}]""").get(0);

        assertEquals("https://static01.nyt.com/images/2019/03/07/a.jpg", article.getThumbnailUrl());
    }

    @Test
    public void multimediaObject_prefersDefaultRendition() {
        Article article = parse("""
                [{"multimedia": {
                  "caption": "c",
                  "default": {"url": "https://static01.nyt.com/images/a-articleLarge.jpg", "height": 400, "width": 600},
                  "thumbnail": {"url": "https://static01.nyt.com/images/a-thumbStandard.jpg", "height": 75, "width": 75}
                }}]""").get(0);

        assertEquals("https://static01.nyt.com/images/a-articleLarge.jpg", article.getThumbnailUrl());
    }

    @Test
    public void multimediaObject_withBlankUrls_hasNoThumbnail() {
        Article article = parse("""
                [{"multimedia": {"default": {"url": ""}, "thumbnail": {"url": ""}}}]""").get(0);

        assertNull(article.getThumbnailUrl());
    }

    @Test
    public void missingOrPlaceholderFields_areNull() {
        Article article = parse("[{\"news_desk\": \"None\", \"multimedia\": null}]").get(0);

        assertNull(article.getNewsDesk());
        assertNull(article.getHeadline());
        assertNull(article.getThumbnailUrl());
    }

    @Test
    public void missingDocs_isAnEmptyList() {
        assertTrue(new Gson().fromJson("{\"response\":{\"docs\":null}}", SearchResponse.class)
                .articles().isEmpty());
        assertTrue(new Gson().fromJson("{}", SearchResponse.class).articles().isEmpty());
    }
}
