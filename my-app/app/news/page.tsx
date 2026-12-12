import Image from 'next/image';
import landingbackground from '../../public/holographic-rainbow2.jpg'
import NewsArticle from '@/components/NewsArticle';

// The news page is another static page on the site.
// It simply displays some selected articles of recent art events for users to explore, if interested.
export default function News() {
  return (
    <div>
      <div className="relative w-full overflow-hidden">
        <Image
          src={landingbackground}
          alt="Landing Page Background Graphic"
          className="w-full h-150"
        />

        <div className="text-5xl text-black absolute inset-0 flex flex-col items-center justify-center text-center">
          <p>What&apos;s goin on?</p>
          <h1 className="text-9xl font-londrina font-bold">Recent News</h1>
        </div>
      </div>

      <div className="flex flex-col items-center justify-center text-center gap-6 pt-16 pb-16">
        <p className="text-5xl text-black" >Our current curated selection...</p>
        <NewsArticle 
            title="Van Gogh Painting Shatters Auction Record With $190 Million Sale"
            description="Vincent van Gogh's Châtaigniers en fleurs sold at Sotheby's in New York on November 18, breaking the artist's previous record of $117.2 million after a three-minute bidding battle. The sale nearly collapsed days earlier when heirs of a former owner said the painting had been sold under duress during Nazi persecution. A last-minute deal with the heirs cleared the way, and it sold for $190.4 million with fees."
            url="https://www.cnn.com/2026/11/18/style/vincent-van-gogh-painting-auction-record"
            source="CNN"
        />
        <NewsArticle 
            title="Sotheby's Posts Biggest Night in Its History"
            description="Sotheby's took in a record $777.8 million across two New York evening sales on November 18, topping its previous high of $706 million from November 2025. Cézanne's Arlequin sold for $111 million, and the modern section set new records for Mary Cassatt, Aaron Douglas, René Magritte and Frida Kahlo."
            url="https://usaartnews.com/auctions/sothebys-achieves-record-7778-million-in-november-evening-sales/"
            source="USA Art News"
        />
        <NewsArticle 
            title="Kandinsky Hits $85.8 Million at Christie's"
            description="Wassily Kandinsky's Betonte Ecken sold for $85.8 million on November 17, above its $60 to $80 million estimate and a new record for the artist. Klimt's Litzlbergkeller followed at $82.3 million. Christie's 20th-century evening sale brought in $627 million with fees."
            url="https://whitewall.art/art/best-fall-art-exhibitions-auctions-2026/"
            source="Whitewall"
        />
        <NewsArticle 
            title="Kusama Sets Record as Sotheby's Opens New York Auction Week"
            description="Yayoi Kusama's 1960 Infinity Nets painting No. 3P.B. sold for $15 million with fees on November 16, a new auction high for the artist, who died in August at age 97. The sale was part of an evening that totaled $378.7 million."
            url="https://luxury.it/sothebys-new-york-november-2026-results-kusama-record/"
            source="Luxury.it"
        />
        <NewsArticle 
            title="Rebranded London Museum Opens £437 Million Home in Smithfield"
            description="The museum formerly known as the Museum of London opened its new home in Smithfield on November 28, in a group of restored historic buildings, almost exactly 50 years after the original opened in 1976. The museum covers 2,000 years of the capital's history and is now based in a new location away from London Wall."
            url="https://www.theartnewspaper.com/2026/11/24/fatbergs-pigeons-and-pankhurst-rebranded-london-museum-opens-new-%C2%A3437m-home"
            source="The Art Newspaper"
        />
        
      </div>

      
    </div>
  );
}