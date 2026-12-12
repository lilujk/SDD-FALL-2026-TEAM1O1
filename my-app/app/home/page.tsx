import React from 'react';
import Image from 'next/image';
import landingbackground from '../../public/holographic-rainbow2.jpg'
import ResourceTag from '../../components/ResourceTag';
import Link from 'next/link';

// A preset list of featured topics for new users to browse, in case they are unsure where to start. 
const featuredTopicsTags = [
  <ResourceTag key="calligraphy" name="Calligraphy" type="topical" isReal id="3" />,
  <ResourceTag key="hues" name="Hues" type="topical" isReal id="7" />,
  <ResourceTag key="digitalart" name="Digital Art" type="topical" isReal id="11" />,
  <ResourceTag key="landscape" name="Landscape" type="topical" isReal id="17" />,
  <ResourceTag key="sketching" name="Sketching" type="topical" isReal id="12" />,
  <ResourceTag key="typography" name="Typography" type="topical" isReal id="10" />,
  <ResourceTag key="humanbody" name="Human Body" type="topical" isReal id="15" />,
  <ResourceTag key="painting" name="Painting" type="topical" isReal id="16" />,
];

export default function Home() {
  return <div>
    
    <div className="relative w-full overflow-hidden">
      <Image
        src={landingbackground}
        alt="Landing Page Background Graphic"
        className="w-full h-150"
      />

      <div className="text-5xl text-black absolute inset-0 flex flex-col items-center justify-center text-center">
        <p>Welcome to...</p>
        <h1 className="text-9xl font-londrina font-bold">Art 1O1</h1>
        <p>create &#x2022; learn &#x2022; share</p>
      </div>
    </div>

    <div className="w-full overflow-hidden flex flex-col items-center justify-center pt-16">
      <h1 className="text-6xl text-black">Featured Topics</h1>
      <p className="pt-2 text-2xl text-black">Here is a list of tags that our community members decide weekly should be focused.</p>
      
      {/* The preset list of featured topics is hard coded, but can be edited above 
          There are three rows of the featured tags, just for fun. */}
      <div className="flex flex-row flex-wrap pt-10 items-center justify-center">
        <div className="w-1/2 overflow-hidden py-6">
          <div className="relative flex overflow-x-hidden">
            <div className="animate-marquee flex">
              {[...featuredTopicsTags, ...featuredTopicsTags].map((tag, index) => (
                <div key={index} className="shrink-0 pr-4">
                  {tag}
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
      <div className="flex flex-row flex-wrap pt-0 items-center justify-center">
        <div className="w-1/2 overflow-hidden py-6">
          <div className="relative flex overflow-x-hidden">
            <div className="animate-marquee flex">
              {[...featuredTopicsTags, ...featuredTopicsTags].map((tag, index) => (
                <div key={index} className="shrink-0 pr-4">
                  {tag}
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
      <div className="flex flex-row flex-wrap pt-0 items-center justify-center">
        <div className="w-1/2 overflow-hidden py-6">
          <div className="relative flex overflow-x-hidden">
            <div className="animate-marquee flex">
              {[...featuredTopicsTags, ...featuredTopicsTags].map((tag, index) => (
                <div key={index} className="shrink-0 pr-4">
                  {tag}
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>

    <div className="p-20">
      <Link
        href="../news"
        className="group mx-auto mt-10 block w-5/6 border-y-4 border-double border-black bg-pink-100 px-4 py-3 text-center hover:bg-pink-200 focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-black"
      >
        <h1 className="hover:font-serif text-6xl font-black tracking-tight text-black group-hover:underline">
          Recent News
        </h1>
        <p className="mt-1 border-t border-black pt-1 text-2xl italic text-black">
          Today&apos;s headlines, hot off the press
        </p>
      </Link>
    </div>

    {/* Informational blurb. */}
    <div className="flex flex-row items-center justify-center pt-16 pr-16 pl-16 pb-20 m-10">
      <div className="w-1/2 flex flex-col items-center justify-center">
        <h1 className="text-6xl text-black">Join Us!</h1>
        <p className="pt-2 text-2xl text-black">Together we are a large community of artists striving to improve and share our skills. Join our moderated resource archive where you can post, learn, and share!</p>
      </div>
      <div className="w-1/2 flex flex-col items-center justify-center">
        <Link 
          className="w-5/6 mt-10 border-2 border-solid border-black rounded-lg p-4 bg-pink-100"
          href="../about">
          <h1 className="text-black">Learn More</h1>
        </Link>
        <Link 
          className="w-5/6 mt-10 border-2 border-solid border-black rounded-lg p-4 bg-blue-100"
          href="../account-management/signup">
          <h1 className="text-black">Sign Up</h1>
        </Link>
      </div>
    </div>
    
  </div>;
}