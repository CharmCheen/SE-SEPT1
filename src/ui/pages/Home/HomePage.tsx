import React from 'react';
import AppMenu from '../../components/Menu';
import './HomePage.scss';
import { Card, Image } from 'antd';


const HomePage: React.FC = () => {

    return (
      <div className="HomePage">
        <Image className="zuul-image" preview={false} src="/World-Of-Zuul.png"/>
        <Card className="home-card" variant='borderless'>
          <AppMenu />
        </Card>
      </div>
    )
}

export default HomePage;