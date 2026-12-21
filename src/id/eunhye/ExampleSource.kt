package eu.kanade.tachiyomi.animeextension.id.eunhye

import eu.kanade.tachiyomi.animesource.model.AnimeFilterList
import eu.kanade.tachiyomi.animesource.model.SAnime
import eu.kanade.tachiyomi.animesource.model.SEpisode
import eu.kanade.tachiyomi.animesource.model.Video
import eu.kanade.tachiyomi.animesource.online.ParsedAnimeHttpSource
import eu.kanade.tachiyomi.network.GET
import okhttp3.Request
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import eu.kanade.tachiyomi.animesource.model.Hoster
import okhttp3.Response

class ExampleSource : ParsedAnimeHttpSource() {

    override val name = "EunHye Sample"
    override val baseUrl = "https://example.com"
    override val lang = "id"
    override val supportsLatest = true

    // Daftar film/anime populer
    override fun popularAnimeRequest(page: Int): Request {
        return GET("$baseUrl/popular?page=$page", headers)
    }

    override fun popularAnimeSelector() = "article.item"

    override fun popularAnimeFromElement(element: Element): SAnime {
        return SAnime.create().apply {
            title = element.select("h3").text()
            setUrlWithoutDomain(element.select("a").attr("href"))
            thumbnail_url = element.select("img").attr("src")
        }
    }

    override fun popularAnimeNextPageSelector() = "a.next-page"

    // Daftar terbaru (bisa disamakan dulu)
    override fun latestUpdatesRequest(page: Int) = popularAnimeRequest(page)
    override fun latestUpdatesSelector() = popularAnimeSelector()
    override fun latestUpdatesFromElement(element: Element) = popularAnimeFromElement(element)
    override fun latestUpdatesNextPageSelector() = popularAnimeNextPageSelector()

    // Pencarian
    override fun searchAnimeRequest(page: Int, query: String, filters: AnimeFilterList): Request {
        return GET("$baseUrl/search?q=$query&page=$page", headers)
    }

    override fun searchAnimeSelector() = popularAnimeSelector()
    override fun searchAnimeFromElement(element: Element) = popularAnimeFromElement(element)
    override fun searchAnimeNextPageSelector() = popularAnimeNextPageSelector()

    // Detail judul
    override fun animeDetailsParse(document: Document): SAnime {
        return SAnime.create().apply {
            description = document.select("div.synopsis").text()
            genre = document.select("div.genres a").joinToString { it.text() }
        }
    }

    // Daftar episode
    override fun episodeListSelector() = "ul.episode-list li a"

    override fun episodeFromElement(element: Element): SEpisode {
        return SEpisode.create().apply {
            name = element.text()
            setUrlWithoutDomain(element.attr("href"))
        }
    }

    // Link video (.mp4 / .m3u8)
    override fun videoListSelector() = "video source"

    override fun videoFromElement(element: Element): Video {
        val videoUrl = element.attr("src")
        return Video(videoUrl, "Default", videoUrl)
    }

    override fun videoUrlParse(document: Document): String = throw UnsupportedOperationException()
    override fun hosterListParse(response: Response): List<Hoster> {
    return emptyList()
}
}
