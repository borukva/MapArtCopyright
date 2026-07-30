# Map art Copyright
Server-side mod designed to note the author who created the map. Allows to disable map copying.
***
![How copyright looks](https://cdn.modrinth.com/data/oI6kpFqG/images/06b8185f18d6da844fa0b8c1ce2ded71dc2bfbde.png)
***
Default config values:
```yaml
# You can change how many of them are displayed
maxPlayersInLore: 3

# Nobody can make a copy of a map (except authors if 'authorsCanCopy' is 'true')
disableCopy: true
authorsCanCopy: true

# Main author can transfer a canvas to the public domain (all players can copy the canvas).
# Doesn't work if `disableCopy` is `false`
publicDomainFeature: true
```

You can manage config in-game with the command `/map-art config <config-value>`. <br>
To use this command you need the permission `map-art-copyright.change-config`. <br>
(Alternatively, you can change it manually in `config/map-art-copyright/map-art-copyright.yml`)
Also you can change `config/map-art-copyright/lang.yml` file, which translates mod's text.

To use `/map-art add <player>` or `/map-art remove <player>` you need to be main author (the first who created filled map) or have the `map-art-copyright.add-author`, `map-art-copyright.remove-author` permissions. <br>
Also you can allow anybody to copy your art with `/map-art change-accessibility` command. After transferring art to public domain it can also be crafted by crafter. You can use the command again to remove your art from public domain.

---
**New recipe:** Filled maps can now be cleaned back to empty maps via a shapeless recipe using a water bucket, water bottle, or any other item tagged as `water_items`. This replaces the previous cartography table `cleanMap` mixin feature.

This mod uses [fabric-permission-api](https://github.com/lucko/fabric-permissions-api/). <br>
To manage these permission, you can use [LuckPerms](https://modrinth.com/mod/luckperms) or any other mod that can be used in this way. <br>

---
You can visit my little [contact card](https://somykos.github.io/web/), <br>
And you are welcome to support me via the following links:<br>
<a href="https://ko-fi.com/somyk">
<img src="https://raw.githubusercontent.com/somykOS/web/c03742bd86ca2ce0f6f39bcd3cfe683ad98926a2/public/external/kofi_s_logo_nolabel.svg" alt="ko-fi" width="100"/>
</a>
<a href="https://send.monobank.ua/jar/8RCzun35pC">
<img src="https://raw.githubusercontent.com/somykOS/web/5ac2e685429eb0cc369dc220ce3b93d2a22893c0/public/external/monobank_logo.svg" alt="monobank" width="80"/>
</a>
