import React from 'react';
import AppMenu from '../../components/Menu';
import './HomePage.scss';
import { Card, Image } from 'antd';
import worldOfZuul from '/World-Of-Zuul.png';


const HomePage: React.FC = () => {

    return (
      <div className="HomePage">
        <Image className="zuul-image" preview={false} src={worldOfZuul}/>
        <Card className="home-card" variant='borderless'>
          <AppMenu />
        </Card>
      </div>
    )
}

export default HomePage;