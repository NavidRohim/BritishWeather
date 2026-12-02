# British Weather (It's bad..)

This mod will change your in-game weather to your current weather in real life.

By default, BritishWeather will get your current weather by your IP.
But, you can change this so it gets it via Postcode or Latitude/Longitude.

Now fuck off mate

*If you cannot tell, this mod is a joke. And if you couldn't tell, that's honestly 100% your fault.*

### Actual technical disclaimers and notes.. if you want.

Currently, I use these endpoints / APIs to determine your weather.

- https://checkip.amazonaws.com (To fetch IP)
- https://postcodes.io (To fetch Lat/Long via your Postcode)
- https://ip-api.com (To fetch Lat/Long via your IP)
- https://open-meteo.com/ (To fetch weather using Lat/Long)

YACL is required on both client and server, ModMenu is also required on the client. So download them. If you have a technical issue and it's because one of these are missing, I will pour a pint of Guinness down the sink in your name, which means it's your fault and should feel bad mate. But to be fair, you only need YACL if using NeoForge. We do not support LexForge here because it's deader than my will to live.

*Serious disclaimer: No IP / Postcode / Lat / Long or ANY identifiable information of ANY kind is retained by me by any means. Your location is safe. Your Postcode, IP and or Lat/Long will be cached in your local instance of Minecraft to cut down on unnecessary API calls.*

### Compass

As this project is not very serious, I have bundled another experimental project I am working on which is the compass.

Expect this code to not work at all, be buggy, or not work as "advertised".
This project exists for me to learn, and not to provide true functionality. If you want that, go download another compass mod.

#### Controller controls (Fabric)

Install [Controlify 3.5.3 for Minecraft 26.3](https://modrinth.com/mod/controlify/version/fo76vL20) on the client. In Controlify's controller bindings, look for **British Weather**. The bindings are unassigned so they don't take over existing controls.

- Assign **Pin view**, then hold it while pressing your assigned button to create, search, edit, delete, track, or teleport to a pin. Teleport still requires permission.
- Bind **Zoom compass in** and **Zoom compass out** for direct zoom without the mouse wheel.
- In the pin search screen, bind **Next search result** and **Previous search result** to change the selected pin. Use Controlify's standard screen controls for buttons and text fields.

Controlify isn't required for keyboard and mouse or on a dedicated server.
