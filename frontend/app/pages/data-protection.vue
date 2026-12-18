<script setup lang="ts">
const breadCrumbItems = [
  { label: "Startseite", icon: "i-lucide-house", to: "/" },
  { label: "Datenschutz", icon: "i-lucide-shield-check" },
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
        Datenschutzerklärung
      </h1>

      <div class="space-y-7">
        <div class="space-y-4">
          <h2 class="text-xl font-semibold tracking-tight text-highlighted sm:text-2xl">
            Allgemeiner Hinweis und Pflichtinformationen
          </h2>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Benennung der verantwortlichen Stelle</h3>
            <p class="text-base leading-7 text-highlighted">
              Die verantwortliche Stelle für die Datenverarbeitung auf dieser Website ist:
            </p>
            <p class="text-base leading-7 text-highlighted">
              Dr. Christian Naser<br />
              Institut für deutsche Philologie, Universität Würzburg<br />
              Am Hubland, 97074 Würzburg<br />
              eMail:
              <a
                href="mailto:jmu-haeuserprojekt@uni-wuerzburg.de"
                class="underline decoration-current/30 underline-offset-2 transition hover:decoration-current"
                >jmu-haeuserprojekt@uni-wuerzburg.de</a
              >
            </p>
            <p class="text-base leading-7 text-highlighted">
              Die verantwortliche Stelle entscheidet allein oder gemeinsam mit anderen über die Zwecke und Mittel der Verarbeitung von personenbezogenen Daten (z.B. Namen, Kontaktdaten o. Ä.).
            </p>
          </div>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Widerruf Ihrer Einwilligung zur Datenverarbeitung</h3>
            <p class="text-base leading-7 text-highlighted">
              Nur mit Ihrer ausdrücklichen Einwilligung sind einige Vorgänge der Datenverarbeitung möglich. Ein Widerruf Ihrer bereits erteilten Einwilligung ist jederzeit möglich. Für den Widerruf genügt eine formlose Mitteilung per E-Mail. Die Rechtmäßigkeit der bis zum Widerruf erfolgten Datenverarbeitung bleibt vom Widerruf unberührt.
            </p>
          </div>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Recht auf Beschwerde bei der zuständigen Aufsichtsbehörde</h3>
            <p class="text-base leading-7 text-highlighted">
              Als Betroffener steht Ihnen im Falle eines datenschutzrechtlichen Verstoßes ein Beschwerderecht bei der zuständigen Aufsichtsbehörde zu. Zuständige Aufsichtsbehörde bezüglich datenschutzrechtlicher Fragen ist der Landesdatenschutzbeauftragte des Bundeslandes, in dem sich der Sitz unseres Unternehmens befindet. Der folgende Link stellt eine Liste der Datenschutzbeauftragten sowie deren Kontaktdaten bereit:
              <a
                href="https://www.bfdi.bund.de/DE/Infothek/Anschriften_Links/anschriften_links-node.html"
                target="_blank"
                rel="noopener noreferrer"
                class="break-all underline decoration-current/30 underline-offset-2 transition hover:decoration-current"
                >https://www.bfdi.bund.de/DE/Infothek/Anschriften_Links/anschriften_links-node.html</a
              >.
            </p>
          </div>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Recht auf Datenübertragbarkeit</h3>
            <p class="text-base leading-7 text-highlighted">
              Ihnen steht das Recht zu, Daten, die wir auf Grundlage Ihrer Einwilligung oder in Erfüllung eines Vertrags automatisiert verarbeiten, an sich oder an Dritte aushändigen zu lassen. Die Bereitstellung erfolgt in einem maschinenlesbaren Format. Sofern Sie die direkte Übertragung der Daten an einen anderen Verantwortlichen verlangen, erfolgt dies nur, soweit es technisch machbar ist.
            </p>
          </div>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">Recht auf Auskunft, Berichtigung, Sperrung, Löschung</h3>
            <p class="text-base leading-7 text-highlighted">
              Sie haben jederzeit im Rahmen der geltenden gesetzlichen Bestimmungen das Recht auf unentgeltliche Auskunft über Ihre gespeicherten personenbezogenen Daten, Herkunft der Daten, deren Empfänger und den Zweck der Datenverarbeitung und ggf. ein Recht auf Berichtigung, Sperrung oder Löschung dieser Daten. Diesbezüglich und auch zu weiteren Fragen zum Thema personenbezogene Daten können Sie sich jederzeit über die im Impressum aufgeführten Kontaktmöglichkeiten an uns wenden.
            </p>
          </div>

          <div class="space-y-2">
            <h3 class="text-lg font-semibold text-highlighted">SSL- bzw. TLS-Verschlüsselung</h3>
            <p class="text-base leading-7 text-highlighted">
              Aus Sicherheitsgründen und zum Schutz der Übertragung vertraulicher Inhalte, die Sie an uns als Seitenbetreiber senden, nutzt unsere Website eine SSL-bzw. TLS-Verschlüsselung. Damit sind Daten, die Sie über diese Website übermitteln, für Dritte nicht mitlesbar. Sie erkennen eine verschlüsselte Verbindung an der „https://“ Adresszeile Ihres Browsers und am Schloss-Symbol in der Browserzeile.
            </p>
          </div>
        </div>

        <div class="space-y-4 border-t border-default pt-7">
          <h2 class="text-xl font-semibold tracking-tight text-highlighted sm:text-2xl">
            Server-Log-Dateien
          </h2>
          <p class="text-base leading-7 text-highlighted">
            In Server-Log-Dateien erhebt und speichert der Provider der Website automatisch Informationen, die Ihr Browser automatisch an uns übermittelt. Dies sind:
          </p>
          <div class="space-y-1 text-base leading-7 text-highlighted">
            <p>Besuchte Seite auf unserer Domain</p>
            <p>Datum und Uhrzeit der Serveranfrage</p>
            <p>Browsertyp und Browserversion</p>
            <p>Verwendetes Betriebssystem</p>
            <p>Referrer URL</p>
            <p>Hostname des zugreifenden Rechners</p>
            <p>IP-Adresse</p>
          </div>
          <p class="text-base leading-7 text-highlighted">
            Diese Daten sind für uns technisch erforderlich, um Ihnen unsere Website anzuzeigen und die Stabilität und Sicherheit zu gewährleisten. (Rechtsgrundlage der Datenverarbeitung bildet Art. 6 Abs. 1 lit. f DSGVO) Es findet keine Zusammenführung dieser Daten mit anderen Datenquellen statt.
          </p>
        </div>

        <div class="space-y-4 border-t border-default pt-7">
          <h2 class="text-xl font-semibold tracking-tight text-highlighted sm:text-2xl">
            Kontaktformular
          </h2>
          <p class="text-base leading-7 text-highlighted">
            Per Kontaktformular übermittelte Daten werden einschließlich Ihrer Kontaktdaten gespeichert, um Ihre Anfrage bearbeiten zu können oder um für Anschlussfragen bereitzustehen. Eine Weitergabe dieser Daten findet ohne Ihre Einwilligung nicht statt.
          </p>
          <p class="text-base leading-7 text-highlighted">
            Je nach Art der Anfrage ist die Rechtsgrundlage für diese Verarbeitung Art. 6 Abs. 1 lit. b DSGVO für Anfragen, die Sie selbst im Rahmen einer vorvertraglichen Maßnahme stellen oder Art. 6 Abs. 1 S. 1 lit. f DSGVO, wenn Ihre Anfrage sonstiger Art ist. Sollten personenbezogene Daten abgefragt werden, die wir nicht für die Erfüllung eines Vertrages oder zur Wahrung berechtigter Interessen benötigen, erfolgt die Übermittlung an uns auf Basis einer von Ihnen abgegebenen Einwilligung nach Art. 6 Abs. 1 lit. a DSGVO.t vom Widerruf unberührt.
          </p>
          <p class="text-base leading-7 text-highlighted">
            Über das Kontaktformular übermittelte Daten verbleiben bei uns, bis Sie uns zur Löschung auffordern, Ihre Einwilligung zur Speicherung widerrufen oder keine Notwendigkeit der Datenspeicherung mehr besteht. Zwingende gesetzliche Bestimmungen - insbesondere Aufbewahrungsfristen - bleiben unberührt.
          </p>
        </div>

        <div class="space-y-4 border-t border-default pt-7">
          <h2 class="text-xl font-semibold tracking-tight text-highlighted sm:text-2xl">
            Cookies
          </h2>
          <p class="text-base leading-7 text-highlighted">
            Unsere Website verwendet Cookies. Das sind kleine Textdateien, die Ihr Webbrowser auf Ihrem Endgerät speichert. Cookies helfen uns dabei, unser Angebot nutzerfreundlicher, effektiver und sicherer zu machen.
          </p>
          <p class="text-base leading-7 text-highlighted">
            Einige Cookies sind “Session-Cookies.” Solche Cookies werden nach Ende Ihrer Browser-Sitzung von selbst gelöscht. Hingegen bleiben andere Cookies auf Ihrem Endgerät bestehen, bis Sie diese selbst löschen. Solche Cookies helfen uns, Sie bei Rückkehr auf unserer Website wiederzuerkennen.
          </p>
          <p class="text-base leading-7 text-highlighted">
            Mit einem modernen Webbrowser können Sie das Setzen von Cookies überwachen, einschränken oder unterbinden. Viele Webbrowser lassen sich so konfigurieren, dass Cookies mit dem Schließen des Programms von selbst gelöscht werden. Die Deaktivierung von Cookies kann eine eingeschränkte Funktionalität unserer Website zur Folge haben.
          </p>
          <p class="text-base leading-7 text-highlighted">
            Das Setzen von Cookies, die zur Ausübung elektronischer Kommunikationsvorgänge oder der Bereitstellung bestimmter, von Ihnen erwünschter Funktionen (z.B. Warenkorb) notwendig sind, erfolgt auf Grundlage von Art. 6 Abs. 1 lit. f DSGVO. Als Betreiber dieser Website haben wir ein berechtigtes Interesse an der Speicherung von Cookies zur technisch fehlerfreien und reibungslosen Bereitstellung unserer Dienste. Sofern die Setzung anderer Cookies (z.B. für Analyse-Funktionen) erfolgt, werden diese in dieser Datenschutzerklärung separat behandelt.
          </p>
        </div>

        <p class="border-t border-default pt-7 text-sm leading-6 text-dimmed">
          Quelle: Datenschutz-Konfigurator von Herold Unternehmensberatung
        </p>
      </div>
    </section>
  </article>
</template>
