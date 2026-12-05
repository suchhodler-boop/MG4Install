// SPDX-License-Identifier: GPL-3.0-only
package com.mg4.install;
import java.util.*;
/** Extra sources are always present, including offline; GitHub slugs are case-insensitive. */
public final class FeedSources {
 public static List<FeedParser.Repo> merge(Collection<FeedParser.Repo> feed){
  LinkedHashMap<String,FeedParser.Repo> all=new LinkedHashMap<>();
  for(FeedParser.Repo r:feed)if(!r.slug.equalsIgnoreCase("suchhodler-boop/MG4Install"))all.put(r.slug.toLowerCase(Locale.ROOT),r);
  add(all,"suchhodler-boop/MG4Zorst","Live engine-sound synthesizer with configurable voices and driving instruments for the MG4.");
  add(all,"suchhodler-boop/MG4WirelessADP","Enable wireless ADB on compatible MG4 head units; shows IP addresses and connection commands.");
  add(all,"andneg7/rivela360-mg4","Experimental MG4 360-degree camera view with 3D, wheel views, parking guides and recording.");
  add(all,"malys/EVTasker","Safety-gated rule automation and vehicle settings for the MG4 head unit.");
  add(all,"malys/EVABRPUploader","Read-only telemetry uploader for A Better Routeplanner.");
  add(all,"malys/EVChargePilot","Read-only live energy dashboard and local trip analyser.");
  add(all,"malys/EVLauncher","Lightweight replacement home launcher with read-only vehicle telemetry.");
  add(all,"malys/EVSwipe","Swipe launcher and overlay for quick access to apps.");
  add(all,"Skittle6938/MG4Link","Android Auto for the MG4, with wireless and USB connections. Wireless support depends on firmware revision; check the README.");
  return new ArrayList<>(all.values());
 }
 static void add(Map<String,FeedParser.Repo> all,String slug,String description){all.putIfAbsent(slug.toLowerCase(Locale.ROOT),new FeedParser.Repo(slug,description));}
}
