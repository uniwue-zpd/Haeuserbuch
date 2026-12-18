<script setup lang="ts">
const breadCrumbItems = [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Impressum", icon: "i-lucide-scale" },
];
</script>

<template>
  <article
    class="mx-auto w-full max-w-4xl space-y-12 text-base leading-8 text-highlighted sm:text-lg sm:leading-9"
  >
    <UBreadcrumb
      :items="breadCrumbItems"
      :ui="{ linkLabel: 'truncate max-w-[40ch]' }"
    />
    <section>
      <h1
        class="mb-5 text-center font-sans text-3xl font-semibold tracking-tight text-highlighted sm:text-4xl"
      >
        Impressum
      </h1>

      <div class="space-y-7">
        <div class="space-y-4">
          <h2 class="text-xl font-semibold tracking-tight text-highlighted sm:text-2xl">
            1. Impressum
          </h2>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Angaben gemäß § 5 TMG:</h3>
            <p class="text-base leading-7 text-highlighted">
              Institut für deutsche Philologie<br />
              Am Hubland<br />
              97074 Würzburg
            </p>
          </div>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Kontakt:</h3>
            <p class="text-base leading-7 text-highlighted">
              E-Mail:
              <a
                href="mailto:jmu-haeuserprojekt@uni-wuerzburg.de"
                class="underline decoration-current/30 underline-offset-2 transition hover:decoration-current"
                >jmu-haeuserprojekt@uni-wuerzburg.de</a
              >
            </p>
          </div>
        </div>

        <div class="space-y-4 border-t border-default pt-7">
          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Streitschlichtung</h3>
            <p class="text-base leading-7 text-highlighted">
              Wir sind nicht bereit oder verpflichtet, an Streitbeilegungsverfahren vor einer Verbraucherschlichtungsstelle teilzunehmen.
            </p>
          </div>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Haftung für Inhalte</h3>
            <p class="text-base leading-7 text-highlighted">
              Als Diensteanbieter sind wir gemäß § 7 Abs.1 TMG für eigene Inhalte auf diesen Seiten nach den allgemeinen Gesetzen verantwortlich. Nach §§ 8 bis 10 TMG sind wir als Diensteanbieter jedoch nicht verpflichtet, übermittelte oder gespeicherte fremde Informationen zu überwachen oder nach Umständen zu forschen, die auf eine rechtswidrige Tätigkeit hinweisen.
            </p>
            <p class="text-base leading-7 text-highlighted">
              Verpflichtungen zur Entfernung oder Sperrung der Nutzung von Informationen nach den allgemeinen Gesetzen bleiben hiervon unberührt. Eine diesbezügliche Haftung ist jedoch erst ab dem Zeitpunkt der Kenntnis einer konkreten Rechtsverletzung möglich. Bei Bekanntwerden von entsprechenden Rechtsverletzungen werden wir diese Inhalte umgehend entfernen.
            </p>
          </div>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Haftung für Links</h3>
            <p class="text-base leading-7 text-highlighted">
              Unser Angebot enthält Links zu externen Webseiten Dritter, auf deren Inhalte wir keinen Einfluss haben. Deshalb können wir für diese fremden Inhalte auch keine Gewähr übernehmen. Für die Inhalte der verlinkten Seiten ist stets der jeweilige Anbieter oder Betreiber der Seiten verantwortlich. Die verlinkten Seiten wurden zum Zeitpunkt der Verlinkung auf mögliche Rechtsverstöße überprüft. Rechtswidrige Inhalte waren zum Zeitpunkt der Verlinkung nicht erkennbar.
            </p>
            <p class="text-base leading-7 text-highlighted">
              Eine permanente inhaltliche Kontrolle der verlinkten Seiten ist jedoch ohne konkrete Anhaltspunkte einer Rechtsverletzung nicht zumutbar. Bei Bekanntwerden von Rechtsverletzungen werden wir derartige Links umgehend entfernen.
            </p>
          </div>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Urheberrecht</h3>
            <p class="text-base leading-7 text-highlighted">
              Die durch die Seitenbetreiber erstellten Inhalte und Werke auf diesen Seiten unterliegen dem deutschen Urheberrecht. Die Vervielfältigung, Bearbeitung, Verbreitung und jede Art der Verwertung außerhalb der Grenzen des Urheberrechtes bedürfen der schriftlichen Zustimmung des jeweiligen Autors bzw. Erstellers. Downloads und Kopien dieser Seite sind nur für den privaten, nicht kommerziellen Gebrauch gestattet.
            </p>
            <p class="text-base leading-7 text-highlighted">
              Soweit die Inhalte auf dieser Seite nicht vom Betreiber erstellt wurden, werden die Urheberrechte Dritter beachtet. Insbesondere werden Inhalte Dritter als solche gekennzeichnet. Sollten Sie trotzdem auf eine Urheberrechtsverletzung aufmerksam werden, bitten wir um einen entsprechenden Hinweis. Bei Bekanntwerden von Rechtsverletzungen werden wir derartige Inhalte umgehend entfernen. Die Nutzung der Fotos auf der Seite ist abgesprochen, große Teile sind Stockfotos von pixabay.com oder eigene Aufnahmen.
            </p>
            <p class="text-base leading-7 text-muted">
              Quelle:<br />
              eRecht24
            </p>
          </div>
        </div>
      </div>
    </section>
  </article>
</template>
