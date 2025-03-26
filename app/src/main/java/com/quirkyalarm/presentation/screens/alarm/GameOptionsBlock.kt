package com.quirkyalarm.presentation.screens.alarm

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.quirkyalarm.R
import com.quirkyalarm.domain.model.Choice
import com.quirkyalarm.domain.model.Difficulty
import com.quirkyalarm.presentation.screens.common.CircularGifImage
import com.quirkyalarm.theme.BodyMedium12Grey
import com.quirkyalarm.theme.BrandColor
import com.quirkyalarm.theme.Grey03Color
import com.quirkyalarm.theme.Heading12Grey
import com.quirkyalarm.theme.WhiteColor

@Composable
fun GameOptionsBlock(viewModel: AlarmViewModel) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 4.dp,
        color = WhiteColor
    ) {
        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            SectionWithTitle(
                title = "CHOOSE YOUR BUDDY",
                content = { BuddySelectionRow(viewModel.chooseYourBuddy) }
            )

            SectionDivider()

            SectionWithTitle(
                title = "PICK A GAME",
                content = { GameSelectionRow(viewModel.pickAGame) }
            )

            SectionDivider()

            SectionWithTitle(
                title = "SET DIFFICULTY",
                content = { DifficultySelectionRow(viewModel.difficulties) }
            )

            SectionDivider()

            GamePreviewButton(text = "Game Preview", modifier = Modifier.padding(horizontal = 8.dp))
        }
    }
}

@Composable
fun SectionWithTitle(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp)
    ) {
        Heading12Grey(text = title)
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}

@Composable
fun SectionDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp, horizontal = 16.dp)
            .height(1.dp)
            .background(Grey03Color.copy(alpha = 0.2f))
    )
}

@Composable
fun BuddySelectionRow(buddies: List<Choice>) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(end = 16.dp)
    ) {
        items(buddies) { buddy ->
            CircularSelectableBuddy(
                name = buddy.name,
                icon = buddy.icon,
                isSelected = buddy.isSelected
            )
        }
    }
}

@Composable
fun CircularSelectableBuddy(
    name: String,
    icon: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val circleSize = 72.dp
    val borderColor = if (isSelected) Color.Transparent else Grey03Color
    val backgroundColor = if (isSelected) BrandColor else Color.Transparent
    val textColor = if (isSelected) BrandColor else Grey03Color
    val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal

    Column(
        modifier = modifier.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(circleSize)
                .clip(CircleShape)
                .background(backgroundColor)
                .border(
                    width = 1.dp,
                    color = borderColor,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            CircularGifImage(name = icon, modifier = Modifier.size(56.dp))
        }

        Spacer(modifier = Modifier.height(4.dp))

        BodyMedium12Grey(text = name, color = textColor, fontWeight = fontWeight)
    }
}


@Composable
fun GameSelectionRow(games: List<Choice>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(end = 16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(games) { game ->
            GameOption(
                name = game.name,
                icon = game.icon,
                isSelected = game.isSelected
            )
        }
    }
}

@Composable
fun GameOption(name: String, icon: String, isSelected: Boolean) {
    val backgroundColor = if (isSelected) BrandColor else Color.Transparent
    val borderColor = if (isSelected) Color.Transparent else Grey03Color
    val textColor = if (isSelected) Color.White else Grey03Color
    val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularGifImage(name = icon, modifier = Modifier.size(72.dp))
        Spacer(modifier = Modifier.height(8.dp))
        BodyMedium12Grey(text = name, color = textColor, fontWeight = fontWeight)
    }
}

@Composable
fun DifficultySelectionRow(difficulties: List<Difficulty>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(end = 16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(difficulties) { difficulty ->
            DifficultyOption(
                text = difficulty.name,
                isSelected = difficulty.isSelected
            )
        }
    }
}

@Composable
fun DifficultyOption(text: String, isSelected: Boolean) {
    val backgroundColor = if (isSelected) BrandColor else Color.Transparent
    val borderColor = if (isSelected) Color.Transparent else Grey03Color
    val textColor = if (isSelected) Color.White else Grey03Color
    val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        BodyMedium12Grey(text = text, color = textColor, fontWeight = fontWeight)
    }
}

@Composable
fun GamePreviewButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, BrandColor, RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(vertical = 12.dp, horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_ng_blue_play),
                contentDescription = "Play",
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            BodyMedium12Grey(text = text, color = BrandColor, fontWeight = FontWeight.Bold)
        }
    }
}



