<script setup lang="ts">
useHead(() => ({
  title: "Das Würzburger Häuserprojekt - Häuserbuch ohne Häuser",
}));

const breadCrumbItems = [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Projekt", icon: "i-lucide-info" },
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
    <section aria-labelledby="hintergruende-title">
      <h1
        id="hintergruende-title"
        class="mb-5 text-center font-sans text-3xl font-semibold tracking-tight text-highlighted sm:text-4xl"
      >
        Hintergründe
      </h1>
      <div class="space-y-6 text-justify">
        <p>
          Der Luftangriff der Royal Air Force auf Würzburg am 16. März 1945
          kostete etwa 3.600 Menschen das Leben und das über Jahrhunderte
          gewachsene historische Zentrum der Stadt wurde nahezu vollständig
          zerstört. Beim Wiederaufbau orientierte man sich an der bisherigen
          Parzellenaufteilung, doch erfolgten Eingriffe wie
          Straßenverbreiterungen, um die Stadt autogerecht zu gestalten. Bereits
          im Jahr 1945 erstellte der Architekt Josef Peller ein Verzeichnis über
          den Zustand der historischen Bauwerke Würzburgs, aus dem hervorgeht,
          dass durchaus noch Fassaden und Gebäudeteile erhalten geblieben waren,
          die aber dem Wiederaufbau im Wege zu stehen schienen und abgerissen
          wurden, z. B. der Hof zum Großen Willmuth in der Karmelitenstraße 26
          aus dem Jahr 1708. Derartige Maßnahmen wurden 1982 von Jörg Paczkowski
          dokumentiert und sie werfen ein bezeichnendes Licht auf die
          Abbruchmentalität, die sich bis heute nahezu ungebrochen fortgesetzt
          hat.
        </p>
        <p>
          Aber nicht erst die Zerstörungen des Zweiten Weltkrieges haben das
          Stadtbild Würzburgs gravierend verändert, bereits im 19. Jahrhundert
          gab es mehrere Phasen der Vernichtung historischer Bausubstanz. Mit
          dem Ende des Alten Reiches 1803 wurden die meisten der Stadttore
          niedergelegt, um Raum für Handel und Verkehr zu schaffen. Mit der
          Aufhebung der Festungseigenschaft (1856/1867) verschwanden die
          Bastionen, u. a. um Platz für einen Bahnhof zu schaffen. Der größte
          Eingriff ging auf die Einrichtung der Straßenbahn, zunächst
          Pferdebahn, zurück, mit der eine Verbindung vom Hauptbahnhof in die
          Sanderau geschaffen wurde. Dieser Planung fielen die großen Höfe in
          der Sandgasse (heutige Schönbornstraße) und die Ministerialenhöfe in
          der Augustinerstraße zum Opfer. Bis heute sind in den Fundamenten noch
          Reste hochmittelalterlicher Keller erhalten, die alle Veränderungen
          und Feuerstürme überstanden haben. Diese sind die nahezu letzten
          authentischen Zeugnisse der historischen Gestalt der Stadt Würzburg.
        </p>
        <p>
          Auch wenn im Feuersturm des 16. März 1945 zahlreiche Archivalien
          vernichtet wurden, die über die Häuser der Stadt und ihre Bewohner
          Auskunft geben konnten, können verschiedenartige Archivalien des 15.
          bis 19. Jahrhunderts herangezogen werden, die bislang nicht
          ausgewertet bzw. miteinander verknüpft wurden. Hier setzt das Projekt
          an.
        </p>
      </div>
    </section>

    <section aria-labelledby="das-projekt-title">
      <h2
        id="das-projekt-title"
        class="mb-5 text-center font-sans text-3xl font-semibold tracking-tight text-highlighted sm:text-4xl"
      >
        Das Projekt
      </h2>
      <div class="space-y-6 text-justify">
        <p>
          Ziel dieses Projektes ist es, das verlorene Stadtbild Würzburgs zu
          rekonstruieren, den Häusern ihre alten Namen wiederzugeben und von
          ihren Bewohnern – ihren Berufen, ihren Verwandtschaftsverhältnissen
          und ihrem Besitz – zu berichten. Auf der Grundlage einer von Dr.
          Christian Naser erstellten Datenbank wurden Archivalien aus dem
          Staatsarchiv, dem Stadtarchiv und dem Diözesanarchiv Würzburg
          ausgewertet und miteinander verknüpft. Dabei handelt es sich um Karten
          und Pläne, um die Bürgermatrikel der Stadt Würzburg, um Steuerbücher
          und Kirchenmatrikel, die für sich allein genommen einen begrenzten
          Aussagewert haben, aber in der Verbindung mit anderen Quellen ein Bild
          Würzburgs in früheren Jahrhunderten rekonstruieren lassen.
        </p>
        <p>
          Das Projekt wird von der Deutschen Forschungsgemeinschaft (DFG)
          gefördert und ist am Institut für Deutsche Philologie der
          Julius-Maximilians-Universität Würzburg angesiedelt. Projektleiter ist
          Dr. Christian Naser, Kooperationspartner sind das Staatsarchiv
          Würzburg/Kitzingen und das Zentrum für Digitalität und Philosophie
          Kallimachos (ZPD). Unterstützt wird das Würzburger Häuserbuch außerdem
          von der Stadt Würzburg, dem Bayerischen Landesamt für Denkmalpflege
          sowie dem Landesamt für Digitalisierung, Breitband und Vermessung.
        </p>
        <p>
          Ein interdisziplinäres Team bearbeitet die Quellen aus den drei
          Würzburger Archiven – dem Staats-, Stadt- und Diözesanarchiv –, um sie
          in die Datenbank einzupflegen und zu visualisieren. Das ZPD wird eine
          Benutzeroberfläche erstellen, mit deren Hilfe unter verschiedenen
          Fragestellungen recherchiert werden kann. Auf der Grundlage des
          umfangreichen Quellenmaterials können damit Aspekte der
          Sozialtopographie, der Migrationsgeschichte, der städtischen
          Bevölkerungsstruktur sowie der Haus-, Bau- und Kunstgeschichte
          untersucht werden.
        </p>
      </div>
    </section>

    <p class="border-t border-default pt-5 text-sm text-dimmed">
      Bearbeitung: RS, 20.7.2026
    </p>
  </article>
</template>
