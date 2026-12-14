package app.sanskript.enginetext

/**
 * Small openly-authored starter lexicons used by the on-device engine and its tests.
 *
 * These lists are hand-curated for the host engine slice (no third-party word lists
 * are copied). Production language packs arrive through the model/language-pack
 * registry with recorded licenses (PF03).
 */
object BuiltInLexicon {
    /** English starter lexicon in `word<TAB>language<TAB>frequency` form. */
    val englishTsv: String = """
        the	en	80000
        be	en	60000
        to	en	55000
        of	en	50000
        and	en	45000
        a	en	44000
        in	en	40000
        that	en	38000
        have	en	36000
        it	en	35000
        for	en	32000
        not	en	30000
        on	en	29000
        with	en	28000
        he	en	27000
        as	en	26000
        you	en	25000
        do	en	24000
        at	en	23000
        this	en	22000
        but	en	21000
        his	en	20000
        by	en	19000
        from	en	18500
        they	en	18000
        we	en	17500
        say	en	17000
        her	en	16500
        she	en	16000
        or	en	15500
        an	en	15000
        will	en	14500
        my	en	14000
        one	en	13800
        all	en	13600
        would	en	13400
        there	en	13200
        their	en	13000
        what	en	12800
        so	en	12600
        up	en	12400
        out	en	12200
        if	en	12000
        about	en	11800
        who	en	11600
        get	en	11400
        which	en	11200
        go	en	11000
        me	en	10800
        when	en	10600
        make	en	10400
        can	en	10200
        like	en	10000
        time	en	9800
        no	en	9600
        just	en	9400
        him	en	9200
        know	en	9000
        take	en	8800
        people	en	8600
        into	en	8400
        year	en	8200
        your	en	8000
        good	en	7900
        some	en	7800
        could	en	7700
        them	en	7600
        see	en	7500
        other	en	7400
        than	en	7300
        then	en	7200
        now	en	7100
        look	en	7000
        only	en	6900
        come	en	24000
        its	en	6600
        over	en	6500
        think	en	6400
        also	en	6300
        back	en	6200
        after	en	6100
        use	en	6000
        two	en	5900
        how	en	5800
        our	en	5700
        work	en	5600
        first	en	5500
        well	en	5400
        way	en	5300
        even	en	5200
        new	en	5100
        want	en	5000
        because	en	4900
        any	en	4800
        these	en	4700
        give	en	4600
        day	en	4500
        most	en	4400
        us	en	4300
        is	en	42000
        are	en	14000
        was	en	16000
        were	en	9000
        been	en	8000
        has	en	11000
        had	en	10000
        did	en	9500
        does	en	7000
        doing	en	4000
        done	en	3900
        thing	en	3800
        things	en	3700
        great	en	3600
        little	en	3500
        world	en	3400
        where	en	3300
        why	en	3200
        yes	en	3100
        okay	en	3000
        ok	en	2900
        hi	en	2800
        hey	en	2700
        hello	en	25000
        thanks	en	2600
        thank	en	2500
        please	en	2400
        sorry	en	2300
        happy	en	22000
        home	en	30000
        house	en	5000
        help	en	6000
        need	en	4500
        feel	en	3000
        love	en	12000
        life	en	3100
        friend	en	2000
        family	en	2100
        school	en	25000
        student	en	1500
        teacher	en	1200
        dog	en	50000
        cat	en	9000
        bird	en	2000
        sky	en	14000
        sit	en	18000
        set	en	7000
        sat	en	5000
        dot	en	10000
        toy	en	9000
        gone	en	9000
        went	en	8000
        want	en	5000
        awesome	en	15000
        cool	en	4000
        nice	en	3500
        best	en	4000
        better	en	3200
        try	en	18000
        true	en	9000
        truly	en	700
        tru	en	8
        the	en	80000
        them	en	7600
        then	en	7200
        there	en	13200
        these	en	4700
        they	en	18000
        this	en	22000
        those	en	4000
        though	en	2500
        thought	en	3000
        through	en	2200
        throw	en	500
        three	en	4000
        today	en	5000
        tomorrow	en	3000
        tonight	en	2000
        now	en	7100
        new	en	5100
        next	en	4000
        never	en	5000
        ever	en	2000
        every	en	3000
        very	en	6000
        really	en	5000
        ready	en	1500
        right	en	6000
        write	en	2500
        word	en	3000
        words	en	1500
        keyboard	en	4000
        phone	en	4500
        message	en	2500
        send	en	3000
        again	en	6000
        against	en	1500
        ago	en	1500
        use	en	6000
        used	en	2500
        using	en	2000
        usual	en	600
        usually	en	1200
        place	en	3500
        play	en	3000
        plan	en	2000
        question	en	1800
        answer	en	1600
        read	en	3000
        ready	en	1500
        real	en	3500
        reason	en	1500
        remember	en	2000
        run	en	1800
        said	en	6000
        same	en	3500
        saw	en	1500
        ask	en	1500
        asked	en	1000
        start	en	2500
        stay	en	1500
        stop	en	1800
        still	en	4000
        story	en	1400
        sure	en	2500
        talk	en	1500
        tell	en	2200
        thank	en	2500
        think	en	6400
        told	en	1500
        told	en	1500
        try	en	18000
        turn	en	1400
        under	en	1500
        want	en	5000
        watch	en	1400
        water	en	2000
        week	en	2000
        welcome	en	900
        what	en	12800
        when	en	10600
        where	en	3300
        which	en	11200
        while	en	2000
        white	en	1400
        whole	en	1500
        why	en	3200
        will	en	14500
        wish	en	800
        without	en	1500
        woman	en	1500
        wonder	en	800
        word	en	3000
        work	en	5600
        world	en	3400
        worry	en	900
        would	en	13400
        wrong	en	1200
        write	en	2500
        year	en	8200
        young	en	1200
        your	en	8000
        yourself	en	600
        lol	en	6000
        btw	en	1200
        omg	en	900
        ngl	en	400
        tbh	en	500
        idk	en	600
        gonna	en	3000
        wanna	en	2500
        gotta	en	1800
        yeah	en	3000
        yep	en	700
        nope	en	600
        damn	en	1500
        shit	en	1500
        fuck	en	1500
        hell	en	3000
        ass	en	2000
        birthday	en	2000
        morning	en	2500
        afternoon	en	1200
        evening	en	1500
        night	en	2500
        monday	en	1000
        tuesday	en	800
        wednesday	en	700
        thursday	en	700
        friday	en	1200
        saturday	en	1000
        sunday	en	900
        month	en	1500
        minute	en	1200
        hour	en	1200
        second	en	2000
        pizza	en	600
        coffee	en	1200
        food	en	2000
        music	en	1500
        movie	en	1000
        book	en	2500
        books	en	800
        apple	en	1200
        google	en	900
        email	en	1500
        password	en	800
        code	en	2200
        search	en	1800
        name	en	3000
        names	en	500
        number	en	1600
        line	en	1400
        long	en	2500
        form	en	1200
        from	en	18500
        for	en	32000
        four	en	2000
        free	en	1500
        hello	en	25000
        help	en	6000
    """.trimIndent()

    /** French starter lexicon. */
    val frenchTsv: String = """
        le	fr	40000
        la	fr	38000
        les	fr	30000
        de	fr	35000
        des	fr	25000
        et	fr	30000
        un	fr	28000
        une	fr	24000
        est	fr	26000
        que	fr	20000
        qui	fr	18000
        dans	fr	16000
        pour	fr	15000
        pas	fr	18000
        sur	fr	14000
        au	fr	13000
        avec	fr	30000
        quoi	fr	20000
        salut	fr	18000
        bonjour	fr	22000
        merci	fr	16000
        oui	fr	15000
        non	fr	15000
        bien	fr	14000
        tout	fr	13000
        mais	fr	14000
        comme	fr	12000
        plus	fr	12000
        ici	fr	8000
        suis	fr	10000
        es	fr	9000
        sont	fr	8000
        avez	fr	7000
        vous	fr	15000
        nous	fr	12000
        ils	fr	9000
        elles	fr	6000
        zebra	fr	2000
        zèbre	fr	1500
        comment	fr	9000
        pourquoi	fr	7000
        quand	fr	7000
        où	fr	7000
        temps	fr	6000
        monde	fr	6000
        jour	fr	6000
        nuit	fr	5000
        maison	fr	4000
        école	fr	5000
        ecole	fr	2000
        ami	fr	5000
        amour	fr	5000
        famille	fr	5000
        pizza	fr	1000
        café	fr	2000
        avenir	fr	2000
        bientôt	fr	1500
    """.trimIndent()

    /** German starter lexicon used by the QWERTZ fixture. */
    val germanTsv: String = """
        der	de	40000
        die	de	38000
        das	de	30000
        und	de	35000
        ist	de	26000
        ich	de	25000
        du	de	22000
        nicht	de	20000
        ein	de	20000
        eine	de	18000
        mit	de	16000
        zu	de	16000
        haus	de	25000
        guten	de	8000
        morgen	de	9000
        tag	de	9000
        danke	de	8000
        bitte	de	7000
        wie	de	9000
        was	de	9000
        wo	de	7000
        wann	de	5000
        warum	de	5000
        hallo	de	12000
        tschüss	de	3000
        deutsch	de	4000
        deutschland	de	3000
        schule	de	4000
        arbeit	de	4000
        zeit	de	6000
        welt	de	5000
        leben	de	4000
        freund	de	3000
        familie	de	4000
    """.trimIndent()

    /** Nigerian Pidgin starter entries (T04). */
    val pidginTsv: String = """
        abeg	pcm	8000
        wetin	pcm	7000
        dey	pcm	9000
        na	pcm	10000
        sabi	pcm	5000
        how	pcm	5000
        you	pcm	6000
        una	pcm	3000
        dem	pcm	4000
        make	pcm	4000
        shey	pcm	2000
        wahala	pcm	3000
        oga	pcm	2000
        chop	pcm	2000
        go	pcm	5000
        come	pcm	5000
        fine	pcm	3000
        thank	pcm	3000
        plenty	pcm	2000
        small	pcm	2000
    """.trimIndent()

    /** Bigram counts in `previous<TAB>word<TAB>language<TAB>count` form. */
    val bigramsTsv: String = """
        can	you	en	9000
        you	try	en	7000
        you	can	en	5000
        you	are	en	6000
        you	have	en	3000
        you	want	en	4000
        you	know	en	5000
        try	again	en	6000
        to	go	en	4000
        to	be	en	5000
        to	the	en	7000
        to	school	en	3000
        to	home	en	2500
        home	to	en	2200
        i	am	en	7000
        i	love	en	6000
        i	have	en	4000
        i	want	en	3000
        i	think	en	3000
        i	will	en	3000
        it	is	en	6000
        is	a	en	5000
        is	the	en	4000
        is	not	en	4000
        a	good	en	4000
        good	morning	en	3000
        good	night	en	2500
        good	day	en	1500
        thank	you	en	5000
        how	are	en	3500
        what	time	en	3000
        what	is	en	3500
        the	dog	en	2500
        the	cat	en	1500
        the	sky	en	2000
        the	school	en	1800
        the	world	en	2500
        my	home	en	1200
        my	name	en	2500
        my	phone	en	1200
        your	name	en	1500
        with	you	en	2000
        with	me	en	2000
        in	the	en	6000
        of	the	en	5000
        and	the	en	3000
        se	you	en	10
        merci	beaucoup	fr	2000
        comment	ça	fr	2500
        comment	va	fr	2000
        bonjour	comment	fr	1000
        guten	morgen	de	3500
        guten	tag	de	2500
        wie	geht	de	2500
        ich	bin	de	3000
        meine	familie	de	1200
    """.trimIndent()

    /** Builds the starter multilingual dictionary (all four starter languages). */
    fun dictionary(): WordDictionary =
        WordDictionary.fromTsv(listOf(englishTsv, frenchTsv, germanTsv, pidginTsv).joinToString("\n"))

    /** Builds a starter language model over the starter dictionary and bigrams. */
    fun languageModel(dictionary: WordDictionary = dictionary()): LanguageModel =
        LanguageModel.fromDictionary(dictionary, BigramData.fromTsv(bigramsTsv))

    /** Default QWERTY English decoder wired to the starter lexicon. */
    fun englishDecoder(): WordDecoder {
        val dictionary = dictionary().filterLanguages(setOf("en"))
        return WordDecoder(
            layout = TouchLayout.qwerty(),
            dictionary = dictionary,
            languageModel = languageModel(dictionary)
        )
    }
}

/**
 * Parsed bigram counts for a [LanguageModel].
 *
 * @property counts Map from `(previous, word, language)` to usage count.
 */
class BigramData internal constructor(
    private val counts: Map<Triple<String, String, String>, Long>
) {
    /** Number of stored bigrams. */
    val size: Int get() = counts.size

    /** Count for [previous] → [word] in [language], or zero when unseen. */
    fun count(previous: String, word: String, language: String): Long =
        counts[Triple(previous.lowercase(), word.lowercase(), language)] ?: 0L

    /** All words that follow [previous] in [language], ordered by count descending then word. */
    fun following(previous: String, language: String): List<Pair<String, Long>> =
        counts.asSequence()
            .filter { (key, _) -> key.first == previous.lowercase() && key.third == language }
            .map { (key, count) -> key.second to count }
            .sortedWith(compareByDescending<Pair<String, Long>> { it.second }.thenBy { it.first })
            .toList()

    companion object {
        /** Parses `previous<TAB>word<TAB>language<TAB>count` lines, ignoring blanks and `#` comments. */
        fun fromTsv(source: String): BigramData {
            val counts = HashMap<Triple<String, String, String>, Long>()
            for (raw in source.lineSequence()) {
                val line = raw.trim()
                if (line.isEmpty() || line.startsWith("#")) continue
                val parts = line.split('\t')
                if (parts.size < 4) continue
                val previous = parts[0].lowercase()
                val word = parts[1].lowercase()
                val language = parts[2]
                val count = parts[3].toLongOrNull() ?: continue
                if (previous.isBlank() || word.isBlank() || language.isBlank() || count <= 0) continue
                val key = Triple(previous, word, language)
                counts[key] = (counts[key] ?: 0L) + count
            }
            return BigramData(counts)
        }

        /** Empty bigram table. */
        fun empty(): BigramData = BigramData(emptyMap())
    }
}
