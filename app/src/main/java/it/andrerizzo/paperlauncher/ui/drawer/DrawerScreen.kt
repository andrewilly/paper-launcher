package it.andrerizzo.paperlauncher.ui.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.andrerizzo.paperlauncher.R
import it.andrerizzo.paperlauncher.data.Alphabet
import it.andrerizzo.paperlauncher.data.AppEntry
import it.andrerizzo.paperlauncher.data.AppRepository
import it.andrerizzo.paperlauncher.settings.Prefs
import it.andrerizzo.paperlauncher.ui.AppTile
import it.andrerizzo.paperlauncher.ui.CircleIconButton
import it.andrerizzo.paperlauncher.ui.VectorIcon
import it.andrerizzo.paperlauncher.ui.theme.BookSerif
import it.andrerizzo.paperlauncher.ui.theme.LocalPaper
import kotlinx.coroutines.launch

@Composable
fun DrawerScreen(
    apps: List<AppEntry>,
    prefs: Prefs,
    repository: AppRepository,
    onOpenSettings: () -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onLongPress: (AppEntry) -> Unit
) {
    val palette = LocalPaper.current
    val scale = prefs.fontScale
    var query by rememberSaveable { mutableStateOf("") }

    val filtered = remember(apps, query) {
        apps.filter { Alphabet.matchesQuery(it.label, query) }
    }
    val sections = remember(filtered) {
        Alphabet.buildIndex(filtered.map { it.section })
    }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.all_apps),
                fontFamily = BookSerif,
                fontSize = (22f * scale).sp,
                color = palette.ink,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = filtered.size.toString(),
                fontFamily = BookSerif,
                fontSize = 10.5.sp,
                letterSpacing = 1.4.sp,
                color = palette.inkFaint
            )
            Spacer(Modifier.width(12.dp))
            CircleIconButton(
                iconRes = R.drawable.ic_sliders,
                contentDescription = stringResource(R.string.settings_title),
                size = 30.dp,
                iconSize = 15.dp,
                onClick = onOpenSettings
            )
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VectorIcon(drawableRes = R.drawable.ic_search, size = 15.dp, tint = palette.inkFaint)
            Spacer(Modifier.width(9.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = BookSerif,
                    fontSize = (13f * scale).sp,
                    color = palette.ink
                ),
                cursorBrush = SolidColor(palette.ink),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_hint),
                                fontFamily = BookSerif,
                                fontSize = (13f * scale).sp,
                                color = palette.inkFaint
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(1.dp)
                .background(palette.rule)
        )

        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 26.dp, top = 16.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(filtered, key = { it.key }) { entry ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        AppTile(
                            entry = entry,
                            repository = repository,
                            tileSize = 48.dp,
                            iconSize = 28.dp,
                            labelSize = (9.5f * scale).sp,
                            showLabel = prefs.showLabels,
                            ringed = false,
                            onClick = { onLaunch(entry) },
                            onLongClick = { onLongPress(entry) }
                        )
                    }
                }
            }

            if (sections.size > 1) {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(end = 5.dp, top = 10.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    sections.forEach { (letter, index) ->
                        Text(
                            text = letter.toString(),
                            fontFamily = BookSerif,
                            fontSize = 8.sp,
                            color = palette.inkFaint,
                            modifier = Modifier
                                .clickable {
                                    scope.launch {
                                        if (prefs.animations) {
                                            gridState.animateScrollToItem(index)
                                        } else {
                                            gridState.scrollToItem(index)
                                        }
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}
